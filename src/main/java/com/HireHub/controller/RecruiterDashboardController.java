package com.HireHub.controller;

import com.HireHub.dto.RecruiterDashboardResponse;
import com.HireHub.service.RecruiterDashboardService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/recruiter/dashboard")
@PreAuthorize("hasRole('RECRUITER')")
public class RecruiterDashboardController {
    private final RecruiterDashboardService dashboardService;

    public RecruiterDashboardController(RecruiterDashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping
    public RecruiterDashboardResponse getDashboard(Authentication authentication) {
        return dashboardService.getDashboard(authentication.getName());
    }
}
