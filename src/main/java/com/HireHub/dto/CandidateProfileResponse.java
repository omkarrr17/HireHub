package com.HireHub.dto;

import java.time.LocalDateTime;

public class CandidateProfileResponse {

    private final Long id;
    private final String phone;
    private final String location;
    private final String headline;
    private final String summary;
    private final String skills;
    private final LocalDateTime updatedAt;

    public CandidateProfileResponse(Long id, String phone, String location,
                                    String headline, String summary,
                                    String skills, LocalDateTime updatedAt) {
        this.id = id;
        this.phone = phone;
        this.location = location;
        this.headline = headline;
        this.summary = summary;
        this.skills = skills;
        this.updatedAt = updatedAt;
    }

    public Long getId() { return id; }
    public String getPhone() { return phone; }
    public String getLocation() { return location; }
    public String getHeadline() { return headline; }
    public String getSummary() { return summary; }
    public String getSkills() { return skills; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
