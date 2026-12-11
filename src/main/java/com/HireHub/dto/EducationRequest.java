package com.HireHub.dto;

import com.HireHub.validation.ValidDateRange;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

@ValidDateRange(startField = "startDate", endField = "endDate", currentField = "currentlyStudying")
public class EducationRequest {
    @NotBlank private String institution;
    @NotBlank private String degree;
    private String fieldOfStudy;
    @NotNull private LocalDate startDate;
    private LocalDate endDate;
    private boolean currentlyStudying;
    private String description;
    public EducationRequest() {}
    public String getInstitution() { return institution; }
    public void setInstitution(String institution) { this.institution = institution; }
    public String getDegree() { return degree; }
    public void setDegree(String degree) { this.degree = degree; }
    public String getFieldOfStudy() { return fieldOfStudy; }
    public void setFieldOfStudy(String fieldOfStudy) { this.fieldOfStudy = fieldOfStudy; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public boolean isCurrentlyStudying() { return currentlyStudying; }
    public void setCurrentlyStudying(boolean currentlyStudying) { this.currentlyStudying = currentlyStudying; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
