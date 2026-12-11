package com.HireHub.dto;

import java.time.LocalDate;

public record WorkExperienceResponse(Long id, String company, String jobTitle, String location,
                                     LocalDate startDate, LocalDate endDate, boolean currentlyWorking,
                                     String description) {}
