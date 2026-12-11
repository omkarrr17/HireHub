package com.HireHub.controller;

import com.HireHub.dto.EducationRequest;
import com.HireHub.dto.EducationResponse;
import com.HireHub.service.EducationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/candidate/education")
@PreAuthorize("hasRole('CANDIDATE')")
public class EducationController {
    private final EducationService service;
    public EducationController(EducationService service) { this.service = service; }

    @GetMapping
    public List<EducationResponse> list(Authentication auth) { return service.list(auth.getName()); }

    @PostMapping
    public ResponseEntity<EducationResponse> create(@Valid @RequestBody EducationRequest request, Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(auth.getName(), request));
    }

    @PutMapping("/{id}")
    public EducationResponse update(@PathVariable Long id, @Valid @RequestBody EducationRequest request, Authentication auth) {
        return service.update(auth.getName(), id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, Authentication auth) {
        service.delete(auth.getName(), id);
        return ResponseEntity.noContent().build();
    }
}
