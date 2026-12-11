package com.HireHub.controller;

import com.HireHub.dto.WorkExperienceRequest;
import com.HireHub.dto.WorkExperienceResponse;
import com.HireHub.service.WorkExperienceService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/candidate/experience")
@PreAuthorize("hasRole('CANDIDATE')")
public class WorkExperienceController {
    private final WorkExperienceService service;
    public WorkExperienceController(WorkExperienceService service) { this.service = service; }

    @GetMapping
    public List<WorkExperienceResponse> list(Authentication auth) { return service.list(auth.getName()); }

    @PostMapping
    public ResponseEntity<WorkExperienceResponse> create(@Valid @RequestBody WorkExperienceRequest request, Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(auth.getName(), request));
    }

    @PutMapping("/{id}")
    public WorkExperienceResponse update(@PathVariable Long id, @Valid @RequestBody WorkExperienceRequest request, Authentication auth) {
        return service.update(auth.getName(), id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, Authentication auth) {
        service.delete(auth.getName(), id);
        return ResponseEntity.noContent().build();
    }
}
