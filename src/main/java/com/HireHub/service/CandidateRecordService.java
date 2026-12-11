package com.HireHub.service;

import com.HireHub.entity.User;
import com.HireHub.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class CandidateRecordService {
    private final UserRepository userRepository;

    public CandidateRecordService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User requireCandidate(String email) {
        User user = userRepository.findByEmail(email).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidate not found"));
        if (!"CANDIDATE".equalsIgnoreCase(user.getRole())) {
            throw new AccessDeniedException("Only candidates can manage these records");
        }
        return user;
    }
}
