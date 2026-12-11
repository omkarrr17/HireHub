package com.HireHub.service;

import com.HireHub.dto.ApplicationResponse;
import com.HireHub.entity.Application;
import com.HireHub.entity.Job;
import com.HireHub.entity.User;
import com.HireHub.repository.ApplicationRepository;
import com.HireHub.repository.UserRepository;
import com.HireHub.repository.JobRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final UserRepository userRepository;
    private final JobRepository jobRepository;

    public ApplicationService(
            ApplicationRepository applicationRepository,
            UserRepository userRepository,
            JobRepository jobRepository) {

        this.applicationRepository = applicationRepository;
        this.userRepository = userRepository;
        this.jobRepository = jobRepository;
    }

    // Convert Application entity into DTO
    private ApplicationResponse convertToDTO(Application application) {

        return new ApplicationResponse(
                application.getId(),
                application.getJob().getId(),
                application.getJob().getTitle(),
                application.getJob().getCompanyName(),
                application.getCandidate().getId(),
                application.getCandidate().getFullname(),
                application.getCandidate().getEmail(),
                application.getAppliedAt(),
                application.getStatus()
        );
    }

    // Apply for a job
    @Transactional
    public ApplicationResponse applyForJob(
            Long jobId,
            String candidateEmail) {

        User candidate = userRepository.findByEmail(candidateEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Candidate not found"
                ));

        if (!"CANDIDATE".equalsIgnoreCase(candidate.getRole())) {
            throw new AccessDeniedException(
                    "Only candidates can apply for jobs"
            );
        }

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Job not found"
                ));

        if (job.getStatus() != null &&
                "CLOSED".equalsIgnoreCase(job.getStatus().trim())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Applications are not accepted for closed jobs"
            );
        }

        if (applicationRepository.existsByJobIdAndCandidateId(
                jobId, candidate.getId())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "You have already applied for this job"
            );
        }

        Application application = new Application();

        application.setJob(job);
        application.setCandidate(candidate);
        application.setAppliedAt(LocalDateTime.now());
        application.setStatus("PENDING");

        Application savedApplication =
                applicationRepository.save(application);

        return convertToDTO(savedApplication);
    }

    // Get candidate's own applications
    @Transactional(readOnly = true)
    public List<ApplicationResponse> getMyApplications(
            String candidateEmail) {

        User candidate = userRepository.findByEmail(candidateEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Candidate not found"
                ));

        return applicationRepository.findByCandidate(candidate)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    // Get applications belonging to recruiter
    @Transactional(readOnly = true)
    public List<ApplicationResponse> getApplicationsForRecruiter(
            String recruiterEmail) {

        return applicationRepository
                .findByJob_Recruiter_Email(recruiterEmail)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    // Accept or reject application
    @Transactional
    public ApplicationResponse updateApplicationStatus(
            Long applicationId,
            String status,
            String recruiterEmail) {

        Application application =
                applicationRepository.findById(applicationId)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Application not found"
                        ));

        if (application.getJob().getRecruiter() == null ||
                !application.getJob().getRecruiter()
                        .getEmail().equals(recruiterEmail)) {

            throw new AccessDeniedException(
                    "You are not allowed to update this application"
            );
        }

        String jobStatus = application.getJob().getStatus();
        if (jobStatus != null && "CLOSED".equalsIgnoreCase(jobStatus.trim())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Applications for closed jobs cannot be updated"
            );
        }

        if (!"ACCEPTED".equalsIgnoreCase(status) &&
                !"REJECTED".equalsIgnoreCase(status)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Status must be ACCEPTED or REJECTED"
            );
        }

        application.setStatus(status.toUpperCase());

        Application updatedApplication =
                applicationRepository.save(application);

        return convertToDTO(updatedApplication);
    }
}
