package com.HireHub.service;

import com.HireHub.config.ResumeStorageProperties;
import com.HireHub.dto.ResumeResponse;
import com.HireHub.entity.Resume;
import com.HireHub.entity.User;
import com.HireHub.repository.ResumeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class ResumeService {
    private static final Logger log = LoggerFactory.getLogger(ResumeService.class);
    private static final byte[] PDF_SIGNATURE = {'%', 'P', 'D', 'F', '-'};

    private final ResumeRepository repository;
    private final CandidateRecordService candidates;
    private final ResumeStorageService storage;
    private final ResumeStorageProperties properties;

    public ResumeService(ResumeRepository repository, CandidateRecordService candidates,
                         ResumeStorageService storage, ResumeStorageProperties properties) {
        this.repository = repository;
        this.candidates = candidates;
        this.storage = storage;
        this.properties = properties;
    }

    @Transactional(readOnly = true)
    public List<ResumeResponse> list(String email) {
        User user = candidates.requireCandidate(email);
        return repository.findAllByUserIdOrderByUploadedAtDesc(user.getId()).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ResumeResponse get(String email, Long id) {
        return toResponse(findOwned(email, id));
    }

    @Transactional
    public ResumeResponse upload(String email, MultipartFile file) {
        User user = candidates.requireCandidate(email);
        validate(file);
        String key = storage.store(file);
        cleanupNewFileOnRollback(key);
        try {
            Resume resume = new Resume();
            resume.setUser(user);
            setFileMetadata(resume, file, key);
            return toResponse(repository.save(resume));
        } catch (RuntimeException ex) {
            deleteQuietly(key);
            throw ex;
        }
    }

    @Transactional(readOnly = true)
    public DownloadedResume download(String email, Long id) {
        Resume resume = findOwned(email, id);
        return new DownloadedResume(storage.load(resume.getStorageKey()), resume.getOriginalFilename(), resume.getFileSize());
    }

    @Transactional
    public ResumeResponse replace(String email, Long id, MultipartFile file) {
        Resume resume = findOwned(email, id);
        validate(file);
        String oldKey = resume.getStorageKey();
        String newKey = storage.store(file);
        cleanupNewFileOnRollback(newKey);
        try {
            setFileMetadata(resume, file, newKey);
            ResumeResponse response = toResponse(repository.save(resume));
            afterCommit(() -> deleteQuietly(oldKey));
            return response;
        } catch (RuntimeException ex) {
            deleteQuietly(newKey);
            throw ex;
        }
    }

    @Transactional
    public void delete(String email, Long id) {
        Resume resume = findOwned(email, id);
        String key = resume.getStorageKey();
        repository.delete(resume);
        afterCommit(() -> deleteQuietly(key));
    }

    private Resume findOwned(String email, Long id) {
        User user = candidates.requireCandidate(email);
        return repository.findByIdAndUserId(id, user.getId()).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Resume not found"));
    }

    private void validate(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Resume file is required");
        }
        if (file.getSize() > properties.getMaxFileSize()) {
            throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE, "Resume exceeds the 5 MB limit");
        }
        String filename = file.getOriginalFilename();
        if (filename == null || !filename.toLowerCase(Locale.ROOT).endsWith(".pdf")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Resume must be a PDF file");
        }
        String contentType = file.getContentType();
        if (contentType == null || !"application/pdf".equalsIgnoreCase(contentType.split(";", 2)[0].trim())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Resume content type must be application/pdf");
        }
        try (var input = file.getInputStream()) {
            for (byte signatureByte : PDF_SIGNATURE) {
                if (input.read() != (signatureByte & 0xff)) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "File does not have a valid PDF signature");
                }
            }
        } catch (IOException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Could not read uploaded resume");
        }
    }

    private void setFileMetadata(Resume resume, MultipartFile file, String key) {
        resume.setStorageKey(key);
        resume.setOriginalFilename(safeFilename(file.getOriginalFilename()));
        resume.setContentType("application/pdf");
        resume.setFileSize(file.getSize());
        resume.setUploadedAt(java.time.LocalDateTime.now());
    }

    private String safeFilename(String filename) {
        String base = filename.replace('\\', '/');
        base = base.substring(base.lastIndexOf('/') + 1).replaceAll("[\\r\\n\\p{Cntrl}]", "_").trim();
        if (base.isBlank()) return "resume.pdf";
        return base.length() > 255 ? base.substring(base.length() - 255) : base;
    }

    private ResumeResponse toResponse(Resume resume) {
        return new ResumeResponse(resume.getId(), resume.getOriginalFilename(), resume.getContentType(),
                resume.getFileSize(), resume.getUploadedAt());
    }

    private void afterCommit(Runnable action) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() { action.run(); }
        });
    }

    private void cleanupNewFileOnRollback(String key) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if (status != STATUS_COMMITTED) deleteQuietly(key);
            }
        });
    }

    private void deleteQuietly(String key) {
        try {
            storage.delete(key);
        } catch (RuntimeException ex) {
            log.error("Could not clean up resume storage object {}", key, ex);
        }
    }

    public record DownloadedResume(Resource resource, String filename, long size) {}
}
