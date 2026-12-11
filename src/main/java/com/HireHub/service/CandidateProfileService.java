package com.HireHub.service;

import com.HireHub.dto.CandidateProfileRequest;
import com.HireHub.dto.CandidateProfileResponse;
import com.HireHub.entity.CandidateProfile;
import com.HireHub.entity.User;
import com.HireHub.repository.CandidateProfileRepository;
import com.HireHub.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CandidateProfileService {

    private final CandidateProfileRepository profileRepository;
    private final UserRepository userRepository;

    public CandidateProfileService(CandidateProfileRepository profileRepository,
                                   UserRepository userRepository) {
        this.profileRepository = profileRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public CandidateProfileResponse getProfile(String email) {
        User candidate = getCandidate(email);
        CandidateProfile profile = profileRepository.findByUserId(candidate.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Candidate profile not found"));
        return toResponse(profile);
    }

    @Transactional
    public CandidateProfileResponse createProfile(String email, CandidateProfileRequest request) {
        User candidate = getCandidate(email);
        if (profileRepository.findByUserId(candidate.getId()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Candidate profile already exists");
        }
        CandidateProfile profile = new CandidateProfile();
        profile.setUser(candidate);
        applyRequest(profile, request);
        return toResponse(profileRepository.save(profile));
    }

    @Transactional
    public CandidateProfileResponse updateProfile(String email, CandidateProfileRequest request) {
        User candidate = getCandidate(email);
        CandidateProfile profile = profileRepository.findByUserId(candidate.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Candidate profile not found"));
        applyRequest(profile, request);
        return toResponse(profileRepository.save(profile));
    }

    private User getCandidate(String email) {
        User candidate = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Candidate not found"));
        if (!"CANDIDATE".equalsIgnoreCase(candidate.getRole())) {
            throw new AccessDeniedException("Only candidates can manage a candidate profile");
        }
        return candidate;
    }

    private void applyRequest(CandidateProfile profile, CandidateProfileRequest request) {
        profile.setPhone(request.getPhone());
        profile.setLocation(request.getLocation());
        profile.setHeadline(request.getHeadline());
        profile.setSummary(request.getSummary());
        profile.setSkills(request.getSkills());
    }

    private CandidateProfileResponse toResponse(CandidateProfile profile) {
        return new CandidateProfileResponse(profile.getId(), profile.getPhone(),
                profile.getLocation(), profile.getHeadline(), profile.getSummary(),
                profile.getSkills(), profile.getUpdatedAt());
    }
}
