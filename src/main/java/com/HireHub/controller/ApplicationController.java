package com.HireHub.controller;

import com.HireHub.dto.ApplicationResponse;
import com.HireHub.service.ApplicationService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/applications")
public class ApplicationController {

    private final ApplicationService applicationService;

    public ApplicationController(
            ApplicationService applicationService) {

        this.applicationService = applicationService;
    }

    // Candidate applies for a job
    @PreAuthorize("hasRole('CANDIDATE')")
    @PostMapping("/jobs/{jobId}")
    public ResponseEntity<ApplicationResponse> applyForJob(
            @PathVariable Long jobId,
            Authentication authentication) {

        return ResponseEntity.ok(
                applicationService.applyForJob(
                        jobId,
                        authentication.getName()
                )
        );
    }

    // Candidate views own applications
    @PreAuthorize("hasRole('CANDIDATE')")
    @GetMapping("/my")
    public ResponseEntity<List<ApplicationResponse>> getMyApplications(
            Authentication authentication) {

        return ResponseEntity.ok(
                applicationService.getMyApplications(
                        authentication.getName()
                )
        );
    }

    // Recruiter views applications
    @PreAuthorize("hasRole('RECRUITER')")
    @GetMapping("/recruiter")
    public ResponseEntity<List<ApplicationResponse>>
    getRecruiterApplications(Authentication authentication) {

        return ResponseEntity.ok(
                applicationService.getApplicationsForRecruiter(
                        authentication.getName()
                )
        );
    }

    // Recruiter accepts or rejects application
    @PreAuthorize("hasRole('RECRUITER')")
    @PutMapping("/{applicationId}/status")
    public ResponseEntity<ApplicationResponse>
    updateApplicationStatus(
            @PathVariable Long applicationId,
            @RequestParam String status,
            Authentication authentication) {

        return ResponseEntity.ok(
                applicationService.updateApplicationStatus(
                        applicationId,
                        status,
                        authentication.getName()
                )
        );
    }
}