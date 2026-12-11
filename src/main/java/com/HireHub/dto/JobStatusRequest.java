package com.HireHub.dto;

import jakarta.validation.constraints.NotBlank;

public class JobStatusRequest {
    @NotBlank
    private String status;

    public JobStatusRequest() {}
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
