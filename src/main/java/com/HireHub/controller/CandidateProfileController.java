package com.HireHub.controller;

import com.HireHub.dto.CandidateProfileRequest;
import com.HireHub.dto.CandidateProfileResponse;
import com.HireHub.service.CandidateProfileService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/candidate/profile")
@PreAuthorize("hasRole('CANDIDATE')")
public class CandidateProfileController {

    private final CandidateProfileService profileService;

    public CandidateProfileController(CandidateProfileService profileService) {
        this.profileService = profileService;
    }

    @GetMapping
    public ResponseEntity<CandidateProfileResponse> getProfile(Authentication authentication) {
        return ResponseEntity.ok(profileService.getProfile(authentication.getName()));
    }

    @PostMapping
    public ResponseEntity<CandidateProfileResponse> createProfile(
            @RequestBody CandidateProfileRequest request, Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(profileService.createProfile(authentication.getName(), request));
    }

    @PutMapping
    public ResponseEntity<CandidateProfileResponse> updateProfile(
            @RequestBody CandidateProfileRequest request, Authentication authentication) {
        return ResponseEntity.ok(profileService.updateProfile(authentication.getName(), request));
    }
}
