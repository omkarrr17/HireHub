package com.HireHub.repository;

import com.HireHub.entity.Job;
import com.HireHub.repository.JobApplicationStatisticsProjection;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JobRepository extends JpaRepository<Job, Long>,
        JpaSpecificationExecutor<Job> {

    List<Job> findByRemovedFalseAndTitleContainingIgnoreCase(String title);

    List<Job> findByRemovedFalseAndLocationContainingIgnoreCase(String location);

    List<Job> findByRemovedFalseAndEmploymentTypeIgnoreCase(String employmentType);

    List<Job> findByRemovedFalseAndCompanyNameContainingIgnoreCase(String companyName);

    List<Job> findByRemovedFalse();

    org.springframework.data.domain.Page<Job> findByRemovedFalse(org.springframework.data.domain.Pageable pageable);

    long countByStatusIgnoreCaseAndRemovedFalse(String status);

    long countByStatusIgnoreCase(String status);

    long countByRemovedFalse();

    @Override
    @org.springframework.data.jpa.repository.EntityGraph(attributePaths = "recruiter")
    org.springframework.data.domain.Page<Job> findAll(
            org.springframework.data.jpa.domain.Specification<Job> specification,
            org.springframework.data.domain.Pageable pageable);

    @Query("""
            select j.id as jobId,
                   j.title as jobTitle,
                   coalesce(j.status, 'ACTIVE') as jobStatus,
                   count(a.id) as applicationCount,
                   sum(case when upper(a.status) = 'PENDING' then 1 else 0 end) as pendingApplications,
                   sum(case when upper(a.status) = 'ACCEPTED' then 1 else 0 end) as acceptedApplications,
                   sum(case when upper(a.status) = 'REJECTED' then 1 else 0 end) as rejectedApplications
            from Job j
            left join Application a on a.job = j
            where j.recruiter.id = :recruiterId
            group by j.id, j.title, j.status
            order by j.id
            """)
    List<JobApplicationStatisticsProjection> findDashboardStatisticsByRecruiterId(
            @Param("recruiterId") Long recruiterId);
}
