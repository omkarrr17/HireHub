package com.HireHub.repository;

import com.HireHub.entity.Job;
import org.springframework.data.jpa.domain.Specification;

public class JobSpecification {

    public static Specification<Job> filterJobs(
            String title,
            String location,
            String employmentType,
            String companyName,
            Double minSalary,
            Double maxSalary) {

        return (root, query, criteriaBuilder) -> {

            var predicates = criteriaBuilder.conjunction();

            predicates = criteriaBuilder.and(predicates,
                    criteriaBuilder.isFalse(root.get("removed")));

            if (title != null && !title.isBlank()) {
                predicates = criteriaBuilder.and(predicates,
                        criteriaBuilder.like(
                                criteriaBuilder.lower(root.get("title")),
                                "%" + title.toLowerCase() + "%"
                        ));
            }

            if (location != null && !location.isBlank()) {
                predicates = criteriaBuilder.and(predicates,
                        criteriaBuilder.like(
                                criteriaBuilder.lower(root.get("location")),
                                "%" + location.toLowerCase() + "%"
                        ));
            }

            if (employmentType != null && !employmentType.isBlank()) {
                predicates = criteriaBuilder.and(predicates,
                        criteriaBuilder.equal(
                                criteriaBuilder.lower(root.get("employmentType")),
                                employmentType.toLowerCase()
                        ));
            }

            if (companyName != null && !companyName.isBlank()) {
                predicates = criteriaBuilder.and(predicates,
                        criteriaBuilder.like(
                                criteriaBuilder.lower(root.get("companyName")),
                                "%" + companyName.toLowerCase() + "%"
                        ));
            }

            if (minSalary != null) {
                predicates = criteriaBuilder.and(predicates,
                        criteriaBuilder.greaterThanOrEqualTo(
                                root.get("salary"), minSalary
                        ));
            }

            if (maxSalary != null) {
                predicates = criteriaBuilder.and(predicates,
                        criteriaBuilder.lessThanOrEqualTo(
                                root.get("salary"), maxSalary
                        ));
            }

            return predicates;
        };
    }
}
