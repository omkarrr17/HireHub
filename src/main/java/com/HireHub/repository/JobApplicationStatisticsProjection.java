package com.HireHub.repository;

public interface JobApplicationStatisticsProjection {
    Long getJobId();
    String getJobTitle();
    String getJobStatus();
    Long getApplicationCount();
    Long getPendingApplications();
    Long getAcceptedApplications();
    Long getRejectedApplications();
}
