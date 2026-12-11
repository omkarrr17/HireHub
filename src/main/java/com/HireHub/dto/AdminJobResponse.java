package com.HireHub.dto;

import java.time.LocalDateTime;

public record AdminJobResponse(
        Long id,
        String title,
        String companyName,
        String status,
        String recruiterName,
        String recruiterEmail,
        LocalDateTime createdAt,
        boolean removed,
        LocalDateTime removedAt) {
}
