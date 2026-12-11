package com.HireHub.dto;

import com.HireHub.validation.ValidDateRange;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

@ValidDateRange(startField = "startDate", endField = "endDate", currentField = "currentlyWorking")
public class WorkExperienceRequest {
    @NotBlank private String company;
    @NotBlank private String jobTitle;
    private String location;
    @NotNull private LocalDate startDate;
    private LocalDate endDate;
    private boolean currentlyWorking;
    private String description;
    public WorkExperienceRequest() {}
    public String getCompany() { return company; }
    public void setCompany(String company) { this.company = company; }
    public String getJobTitle() { return jobTitle; }
    public void setJobTitle(String jobTitle) { this.jobTitle = jobTitle; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public boolean isCurrentlyWorking() { return currentlyWorking; }
    public void setCurrentlyWorking(boolean currentlyWorking) { this.currentlyWorking = currentlyWorking; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
