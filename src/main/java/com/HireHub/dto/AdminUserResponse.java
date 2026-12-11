package com.HireHub.dto;

import java.time.LocalDateTime;

public record AdminUserResponse(
        long id,
        String fullName,
        String email,
        String role,
        boolean enabled,
        LocalDateTime createdAt) {
}
