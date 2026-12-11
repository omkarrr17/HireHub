package com.HireHub.service;

import com.HireHub.dto.WorkExperienceRequest;
import com.HireHub.dto.WorkExperienceResponse;
import com.HireHub.entity.User;
import com.HireHub.entity.WorkExperience;
import com.HireHub.repository.WorkExperienceRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
public class WorkExperienceService {
    private final WorkExperienceRepository repository;
    private final CandidateRecordService candidates;

    public WorkExperienceService(WorkExperienceRepository repository, CandidateRecordService candidates) {
        this.repository = repository;
        this.candidates = candidates;
    }

    @Transactional(readOnly = true)
    public List<WorkExperienceResponse> list(String email) {
        User user = candidates.requireCandidate(email);
        return repository.findAllByUserIdOrderByStartDateDesc(user.getId()).stream().map(this::response).toList();
    }

    @Transactional
    public WorkExperienceResponse create(String email, WorkExperienceRequest request) {
        WorkExperience experience = new WorkExperience();
        experience.setUser(candidates.requireCandidate(email));
        apply(experience, request);
        return response(repository.save(experience));
    }

    @Transactional
    public WorkExperienceResponse update(String email, Long id, WorkExperienceRequest request) {
        WorkExperience experience = findOwned(email, id);
        apply(experience, request);
        return response(repository.save(experience));
    }

    @Transactional
    public void delete(String email, Long id) {
        repository.delete(findOwned(email, id));
    }

    private WorkExperience findOwned(String email, Long id) {
        User user = candidates.requireCandidate(email);
        return repository.findByIdAndUserId(id, user.getId()).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Work experience record not found"));
    }

    private void apply(WorkExperience e, WorkExperienceRequest r) {
        e.setCompany(r.getCompany().trim());
        e.setJobTitle(r.getJobTitle().trim());
        e.setLocation(r.getLocation());
        e.setStartDate(r.getStartDate());
        e.setEndDate(r.isCurrentlyWorking() ? null : r.getEndDate());
        e.setCurrentlyWorking(r.isCurrentlyWorking());
        e.setDescription(r.getDescription());
    }

    private WorkExperienceResponse response(WorkExperience e) {
        return new WorkExperienceResponse(e.getId(), e.getCompany(), e.getJobTitle(), e.getLocation(),
                e.getStartDate(), e.getEndDate(), e.isCurrentlyWorking(), e.getDescription());
    }
}
