package com.HireHub.controller;

import com.HireHub.dto.ResumeResponse;
import com.HireHub.service.ResumeService;
import jakarta.validation.constraints.NotNull;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@Validated
@RequestMapping("/api/candidate/resumes")
@PreAuthorize("hasRole('CANDIDATE')")
public class CandidateResumeController {
    private final ResumeService service;

    public CandidateResumeController(ResumeService service) { this.service = service; }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ResumeResponse> upload(@RequestPart("file") @NotNull MultipartFile file,
                                                 Authentication authentication) {
        return ResponseEntity.status(201).body(service.upload(authentication.getName(), file));
    }

    @GetMapping
    public List<ResumeResponse> list(Authentication authentication) {
        return service.list(authentication.getName());
    }

    @GetMapping("/{id}")
    public ResumeResponse get(@PathVariable Long id, Authentication authentication) {
        return service.get(authentication.getName(), id);
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> download(@PathVariable Long id, Authentication authentication) {
        ResumeService.DownloadedResume downloaded = service.download(authentication.getName(), id);
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(downloaded.filename(), StandardCharsets.UTF_8).build();
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .contentLength(downloaded.size())
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .header("X-Content-Type-Options", "nosniff")
                .body(downloaded.resource());
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResumeResponse replace(@PathVariable Long id, @RequestPart("file") @NotNull MultipartFile file,
                                  Authentication authentication) {
        return service.replace(authentication.getName(), id, file);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, Authentication authentication) {
        service.delete(authentication.getName(), id);
        return ResponseEntity.noContent().build();
    }
}
