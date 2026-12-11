package com.HireHub.service;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.HireHub.dto.JobRequest;
import com.HireHub.dto.JobResponse;
import com.HireHub.dto.JobStatusRequest;
import com.HireHub.entity.Job;
import com.HireHub.entity.User;
import com.HireHub.repository.JobRepository;
import com.HireHub.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.*;
import com.HireHub.repository.JobSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import com.HireHub.entity.Job;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class JobService {

    private final JobRepository jobRepository;
    private final UserRepository userRepository;

    public JobService(JobRepository jobRepository,
                      UserRepository userRepository) {
        this.jobRepository = jobRepository;
        this.userRepository = userRepository;
    }

    // Convert Job entity into JobResponse DTO
    private JobResponse convertToResponse(Job job) {

        JobResponse response = new JobResponse();

        response.setId(job.getId());
        response.setTitle(job.getTitle());
        response.setDescription(job.getDescription());
        response.setLocation(job.getLocation());
        response.setEmploymentType(job.getEmploymentType());
        response.setSalary(job.getSalary());
        response.setCompanyName(job.getCompanyName());
        response.setCreatedAt(job.getCreatedAt());
        response.setStatus(job.getStatus() == null ? "ACTIVE" : job.getStatus());

        if (job.getRecruiter() != null) {
            response.setRecruiterName(
                    job.getRecruiter().getFullname()
            );
        }

        return response;
    }

    // Create a job
    public JobResponse createJob(JobRequest request,
                                 String recruiterEmail) {

        User recruiter = userRepository.findByEmail(recruiterEmail)
                .orElseThrow(() ->
                        new RuntimeException("Recruiter not found"));

        Job job = new Job();

        job.setTitle(request.getTitle());
        job.setDescription(request.getDescription());
        job.setLocation(request.getLocation());
        job.setEmploymentType(request.getEmploymentType());
        job.setSalary(request.getSalary());
        job.setCompanyName(request.getCompanyName());
        job.setStatus("ACTIVE");

        job.setRecruiter(recruiter);
        job.setCreatedAt(LocalDateTime.now());

        Job savedJob = jobRepository.save(job);

        return convertToResponse(savedJob);
    }

    // Get all jobs
    @Transactional(readOnly = true)
    public List<JobResponse> getAllJobs() {

        return jobRepository.findByRemovedFalse()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // Get job by ID
    @Transactional(readOnly = true)
    public JobResponse getJobById(Long id) {

        Job job = jobRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Job not found"
                        ));

        if (job.isRemoved()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Job not found");
        }

        return convertToResponse(job);
    }

    // Check recruiter ownership
    private void checkJobOwnership(Job job,
                                   String recruiterEmail) {

        if (job.isRemoved()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Job not found");
        }

        if (job.getRecruiter() == null ||
                !job.getRecruiter().getEmail()
                        .equals(recruiterEmail)) {

            throw new AccessDeniedException(
                    "You are not allowed to modify this job");
        }
    }

    // Update job
    @Transactional
    public JobResponse updateJob(Long id,
                                 JobRequest request,
                                 String recruiterEmail) {

        Job existingJob = jobRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Job not found"
                        ));

        checkJobOwnership(existingJob, recruiterEmail);

        existingJob.setTitle(request.getTitle());
        existingJob.setDescription(request.getDescription());
        existingJob.setLocation(request.getLocation());
        existingJob.setEmploymentType(request.getEmploymentType());
        existingJob.setSalary(request.getSalary());
        existingJob.setCompanyName(request.getCompanyName());

        Job updatedJob = jobRepository.save(existingJob);

        return convertToResponse(updatedJob);
    }

    @Transactional
    public JobResponse updateJobStatus(Long id, JobStatusRequest request, String recruiterEmail) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Job not found"));
        checkJobOwnership(job, recruiterEmail);
        String status = request.getStatus() == null ? "" : request.getStatus().trim().toUpperCase();
        if (!"ACTIVE".equals(status) && !"CLOSED".equals(status)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Status must be ACTIVE or CLOSED");
        }
        job.setStatus(status);
        return convertToResponse(jobRepository.save(job));
    }

    // Delete job
    @Transactional
    public void deleteJob(Long id, String recruiterEmail) {

        Job job = jobRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Job not found"
                        ));

        checkJobOwnership(job, recruiterEmail);

        jobRepository.delete(job);
    }

    // Search jobs by title
    @Transactional(readOnly = true)
    public List<JobResponse> searchJobsByTitle(String title) {

        return jobRepository
                .findByRemovedFalseAndTitleContainingIgnoreCase(title)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // Filter jobs by location
    @Transactional(readOnly = true)
    public List<JobResponse> filterJobsByLocation(String location) {

        return jobRepository
                .findByRemovedFalseAndLocationContainingIgnoreCase(location)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // Filter jobs by employment type
    @Transactional(readOnly = true)
    public List<JobResponse> filterJobsByEmploymentType(
            String employmentType) {

        return jobRepository
                .findByRemovedFalseAndEmploymentTypeIgnoreCase(employmentType)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // Search jobs by company name
    @Transactional(readOnly = true)
    public List<JobResponse> searchJobsByCompany(String companyName) {

        return jobRepository
                .findByRemovedFalseAndCompanyNameContainingIgnoreCase(companyName)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public Page<JobResponse> getAllJobsPaginated(int page, int size, String sortBy, String direction) {

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        return jobRepository.findByRemovedFalse(pageable)
                .map(this::convertToResponse);
    }

    @Transactional(readOnly = true)
    public Page<JobResponse> advancedSearchJobs(
            String title,
            String location,
            String employmentType,
            String companyName,
            Double minSalary,
            Double maxSalary,
            Pageable pageable) {

        if (minSalary != null && maxSalary != null
                && minSalary > maxSalary) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Minimum salary cannot exceed maximum salary"
            );
        }

        Specification<Job> specification =
                JobSpecification.filterJobs(
                        title,
                        location,
                        employmentType,
                        companyName,
                        minSalary,
                        maxSalary
                );

        return jobRepository.findAll(specification, pageable)
                .map(this::convertToResponse);
    }
}
