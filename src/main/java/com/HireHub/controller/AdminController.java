package com.HireHub.controller;

import com.HireHub.dto.AdminJobResponse;
import com.HireHub.dto.AdminUserResponse;
import com.HireHub.dto.AdminUserStatusRequest;
import com.HireHub.dto.PlatformStatisticsResponse;
import com.HireHub.service.AdminService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    private final AdminService adminService;

    public AdminController(AdminService adminService) { this.adminService = adminService; }

    @GetMapping("/users")
    public Page<AdminUserResponse> users(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) Boolean enabled,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        return adminService.findUsers(page, size, search, role, enabled, sortBy, direction);
    }

    @GetMapping("/users/{userId}")
    public AdminUserResponse user(@PathVariable long userId) { return adminService.getUser(userId); }

    @PatchMapping("/users/{userId}/status")
    public AdminUserResponse updateUserStatus(@PathVariable long userId,
                                               @RequestBody AdminUserStatusRequest request,
                                               Authentication authentication) {
        if (request == null || request.getEnabled() == null)
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.BAD_REQUEST, "enabled is required");
        return adminService.setUserEnabled(userId, request.getEnabled(), authentication.getName());
    }

    @GetMapping("/jobs")
    public Page<AdminJobResponse> jobs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Boolean removed,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        return adminService.findJobs(page, size, search, status, removed, sortBy, direction);
    }

    @DeleteMapping("/jobs/{jobId}")
    public ResponseEntity<Void> removeJob(@PathVariable Long jobId) {
        adminService.removeJob(jobId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/statistics")
    public PlatformStatisticsResponse statistics() { return adminService.getStatistics(); }
}
