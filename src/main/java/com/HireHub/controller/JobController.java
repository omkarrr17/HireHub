package com.HireHub.controller;

import com.HireHub.dto.JobRequest;
import com.HireHub.dto.JobResponse;
import com.HireHub.dto.JobStatusRequest;
import jakarta.validation.Valid;
import com.HireHub.service.JobService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/jobs")
public class JobController {

    private final JobService jobService;

    public JobController(JobService jobService) {
        this.jobService = jobService;
    }

    // Create job (Recruiter only)
    @PreAuthorize("hasRole('RECRUITER')")
    @PostMapping
    public ResponseEntity<JobResponse> createJob(
            @RequestBody JobRequest request,
            Authentication authentication) {

        return ResponseEntity.ok(
                jobService.createJob(
                        request,
                        authentication.getName()
                )
        );
    }

    // Get all jobs
    @GetMapping
    public ResponseEntity<List<JobResponse>> getAllJobs() {

        return ResponseEntity.ok(
                jobService.getAllJobs()
        );
    }

    // Get job by ID
    @GetMapping("/{id}")
    public ResponseEntity<JobResponse> getJobById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                jobService.getJobById(id)
        );
    }

    // Search jobs by title
    @GetMapping("/search")
    public ResponseEntity<List<JobResponse>> searchJobs(
            @RequestParam String title) {

        return ResponseEntity.ok(
                jobService.searchJobsByTitle(title)
        );
    }

    // Filter jobs by location
    @GetMapping("/filter/location")
    public ResponseEntity<List<JobResponse>> filterByLocation(
            @RequestParam String location) {

        return ResponseEntity.ok(
                jobService.filterJobsByLocation(location)
        );
    }

    // Filter jobs by employment type
    @GetMapping("/filter/type")
    public ResponseEntity<List<JobResponse>> filterByEmploymentType(
            @RequestParam String employmentType) {

        return ResponseEntity.ok(
                jobService.filterJobsByEmploymentType(employmentType)
        );
    }

    // Search jobs by company
    @GetMapping("/search/company")
    public ResponseEntity<List<JobResponse>> searchByCompany(
            @RequestParam String companyName) {

        return ResponseEntity.ok(
                jobService.searchJobsByCompany(companyName)
        );
    }

    // Update job (Recruiter/owner only)
    @PreAuthorize("hasRole('RECRUITER')")
    @PutMapping("/{id}")
    public ResponseEntity<JobResponse> updateJob(
            @PathVariable Long id,
            @RequestBody JobRequest request,
            Authentication authentication) {

        return ResponseEntity.ok(
                jobService.updateJob(
                        id,
                        request,
                        authentication.getName()
                )
        );
    }

    @PreAuthorize("hasRole('RECRUITER')")
    @PatchMapping("/{id}/status")
    public ResponseEntity<JobResponse> updateJobStatus(
            @PathVariable Long id,
            @Valid @RequestBody JobStatusRequest request,
            Authentication authentication) {
        return ResponseEntity.ok(jobService.updateJobStatus(
                id, request, authentication.getName()));
    }

    // Delete job (Recruiter/owner only)
    @PreAuthorize("hasRole('RECRUITER')")
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteJob(
            @PathVariable Long id,
            Authentication authentication) {

        jobService.deleteJob(
                id,
                authentication.getName()
        );

        return ResponseEntity.ok(
                "Job deleted successfully"
        );
    }

    @GetMapping("/paginated")
    public ResponseEntity<Page<JobResponse>> getAllJobsPaginated(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {

        return ResponseEntity.ok(
                jobService.getAllJobsPaginated(page, size, sortBy, direction)
        );
    }

    @GetMapping("/advanced-search")
    public ResponseEntity<Page<JobResponse>> advancedSearchJobs(

            @RequestParam(required = false) String title,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String employmentType,
            @RequestParam(required = false) String companyName,
            @RequestParam(required = false) Double minSalary,
            @RequestParam(required = false) Double maxSalary,

            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {

        Sort sort = direction.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page, size, sort);

        return ResponseEntity.ok(
                jobService.advancedSearchJobs(
                        title,
                        location,
                        employmentType,
                        companyName,
                        minSalary,
                        maxSalary,
                        pageable
                )
        );
    }
}
