package com.HireHub.dto;

public record PlatformStatisticsResponse(
        long totalUsers,
        long totalCandidates,
        long totalRecruiters,
        long totalJobs,
        long activeJobs,
        long closedJobs,
        long totalApplications,
        long pendingApplications,
        long acceptedApplications,
        long rejectedApplications) {
}
