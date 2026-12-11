package com.HireHub.dto;

import java.util.List;

public record RecruiterDashboardResponse(
        long totalJobs,
        long activeJobs,
        long closedJobs,
        long totalApplications,
        long pendingApplications,
        long acceptedApplications,
        long rejectedApplications,
        List<JobApplicationStatistics> jobStatistics) {}
