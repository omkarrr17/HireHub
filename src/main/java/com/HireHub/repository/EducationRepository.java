package com.HireHub.repository;

import com.HireHub.entity.Education;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface EducationRepository extends JpaRepository<Education, Long> {
    List<Education> findAllByUserIdOrderByStartDateDesc(Long userId);
    Optional<Education> findByIdAndUserId(Long id, Long userId);
}
