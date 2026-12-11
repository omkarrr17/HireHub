package com.HireHub.service;

import com.HireHub.dto.JobApplicationStatistics;
import com.HireHub.dto.RecruiterDashboardResponse;
import com.HireHub.entity.User;
import com.HireHub.repository.JobApplicationStatisticsProjection;
import com.HireHub.repository.JobRepository;
import com.HireHub.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class RecruiterDashboardService {
    private final JobRepository jobRepository;
    private final UserRepository userRepository;

    public RecruiterDashboardService(JobRepository jobRepository, UserRepository userRepository) {
        this.jobRepository = jobRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public RecruiterDashboardResponse getDashboard(String recruiterEmail) {
        User recruiter = userRepository.findByEmail(recruiterEmail).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Recruiter not found"));
        if (!"RECRUITER".equalsIgnoreCase(recruiter.getRole())) {
            throw new AccessDeniedException("Only recruiters can view the recruiter dashboard");
        }

        List<JobApplicationStatisticsProjection> rows =
                jobRepository.findDashboardStatisticsByRecruiterId(recruiter.getId());
        long activeJobs = 0;
        long closedJobs = 0;
        long totalApplications = 0;
        long pendingApplications = 0;
        long acceptedApplications = 0;
        long rejectedApplications = 0;
        List<JobApplicationStatistics> jobStatistics = rows.stream().map(row ->
                new JobApplicationStatistics(
                        row.getJobId(), row.getJobTitle(), row.getJobStatus(),
                        zeroIfNull(row.getApplicationCount()),
                        zeroIfNull(row.getPendingApplications()),
                        zeroIfNull(row.getAcceptedApplications()),
                        zeroIfNull(row.getRejectedApplications())))
                .toList();

        for (JobApplicationStatistics job : jobStatistics) {
            if ("CLOSED".equalsIgnoreCase(job.jobStatus())) closedJobs++;
            else activeJobs++; // COALESCE in the query treats legacy NULL as ACTIVE.
            totalApplications += job.applicationCount();
            pendingApplications += job.pendingApplications();
            acceptedApplications += job.acceptedApplications();
            rejectedApplications += job.rejectedApplications();
        }

        return new RecruiterDashboardResponse(jobStatistics.size(), activeJobs, closedJobs,
                totalApplications, pendingApplications, acceptedApplications,
                rejectedApplications, jobStatistics);
    }

    private long zeroIfNull(Long value) { return value == null ? 0L : value; }
}
