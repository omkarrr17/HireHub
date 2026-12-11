package com.HireHub.dto;

import java.time.LocalDateTime;

public record ResumeResponse(Long id, String originalFilename, String contentType,
                             long fileSize, LocalDateTime uploadedAt) {}
