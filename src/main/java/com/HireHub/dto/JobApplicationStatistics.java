package com.HireHub.dto;

public record JobApplicationStatistics(
        Long jobId,
        String jobTitle,
        String jobStatus,
        long applicationCount,
        long pendingApplications,
        long acceptedApplications,
        long rejectedApplications) {}
