package com.HireHub.repository;

import com.HireHub.entity.Application;
import com.HireHub.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;


public interface ApplicationRepository
        extends JpaRepository<Application, Long> {

    List<Application> findByCandidate(User candidate);

    List<Application> findByJobId(Long jobId);

    boolean existsByJobIdAndCandidateId(
            Long jobId,
            Long candidateId
    );

    List<Application> findByJob_Recruiter_Email(String recruiterEmail);

    long countByStatusIgnoreCase(String status);
}
