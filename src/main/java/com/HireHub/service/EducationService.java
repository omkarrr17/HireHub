package com.HireHub.service;

import com.HireHub.dto.EducationRequest;
import com.HireHub.dto.EducationResponse;
import com.HireHub.entity.Education;
import com.HireHub.entity.User;
import com.HireHub.repository.EducationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
public class EducationService {
    private final EducationRepository repository;
    private final CandidateRecordService candidates;

    public EducationService(EducationRepository repository, CandidateRecordService candidates) {
        this.repository = repository;
        this.candidates = candidates;
    }

    @Transactional(readOnly = true)
    public List<EducationResponse> list(String email) {
        User user = candidates.requireCandidate(email);
        return repository.findAllByUserIdOrderByStartDateDesc(user.getId()).stream().map(this::response).toList();
    }

    @Transactional
    public EducationResponse create(String email, EducationRequest request) {
        Education education = new Education();
        education.setUser(candidates.requireCandidate(email));
        apply(education, request);
        return response(repository.save(education));
    }

    @Transactional
    public EducationResponse update(String email, Long id, EducationRequest request) {
        Education education = findOwned(email, id);
        apply(education, request);
        return response(repository.save(education));
    }

    @Transactional
    public void delete(String email, Long id) {
        repository.delete(findOwned(email, id));
    }

    private Education findOwned(String email, Long id) {
        User user = candidates.requireCandidate(email);
        return repository.findByIdAndUserId(id, user.getId()).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Education record not found"));
    }

    private void apply(Education e, EducationRequest r) {
        e.setInstitution(r.getInstitution().trim());
        e.setDegree(r.getDegree().trim());
        e.setFieldOfStudy(r.getFieldOfStudy());
        e.setStartDate(r.getStartDate());
        e.setEndDate(r.isCurrentlyStudying() ? null : r.getEndDate());
        e.setCurrentlyStudying(r.isCurrentlyStudying());
        e.setDescription(r.getDescription());
    }

    private EducationResponse response(Education e) {
        return new EducationResponse(e.getId(), e.getInstitution(), e.getDegree(), e.getFieldOfStudy(),
                e.getStartDate(), e.getEndDate(), e.isCurrentlyStudying(), e.getDescription());
    }
}
