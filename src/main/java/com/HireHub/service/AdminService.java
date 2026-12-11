package com.HireHub.service;

import com.HireHub.dto.AdminJobResponse;
import com.HireHub.dto.AdminUserResponse;
import com.HireHub.dto.PlatformStatisticsResponse;
import com.HireHub.entity.Job;
import com.HireHub.entity.User;
import com.HireHub.repository.ApplicationRepository;
import com.HireHub.repository.JobRepository;
import com.HireHub.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Locale;

@Service
public class AdminService {
    private final UserRepository userRepository;
    private final JobRepository jobRepository;
    private final ApplicationRepository applicationRepository;

    public AdminService(UserRepository userRepository, JobRepository jobRepository,
                        ApplicationRepository applicationRepository) {
        this.userRepository = userRepository;
        this.jobRepository = jobRepository;
        this.applicationRepository = applicationRepository;
    }

    @Transactional(readOnly = true)
    public Page<AdminUserResponse> findUsers(int page, int size, String search,
                                             String role, Boolean enabled, String sortBy, String direction) {
        Pageable pageable = pageable(page, size, sortBy, direction,
                "id", "fullname", "email", "role", "createdAt", "enabled");
        Specification<User> spec = (root, query, cb) -> {
            var predicate = cb.conjunction();
            if (search != null && !search.isBlank()) {
                String term = "%" + search.trim().toLowerCase(Locale.ROOT) + "%";
                predicate = cb.and(predicate, cb.or(
                        cb.like(cb.lower(root.get("fullname")), term),
                        cb.like(cb.lower(root.get("email")), term)));
            }
            if (role != null && !role.isBlank())
                predicate = cb.and(predicate, cb.equal(cb.upper(root.get("role")), role.trim().toUpperCase(Locale.ROOT)));
            if (enabled != null)
                predicate = cb.and(predicate, cb.equal(root.get("enabled"), enabled));
            return predicate;
        };
        return userRepository.findAll(spec, pageable).map(this::toUserResponse);
    }

    @Transactional(readOnly = true)
    public AdminUserResponse getUser(long userId) {
        return toUserResponse(userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found")));
    }

    @Transactional
    public AdminUserResponse setUserEnabled(long userId, boolean enabled, String adminEmail) {
        User target = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        if (enabled) {
            target.setEnabled(true);
            return toUserResponse(userRepository.save(target));
        }
        if (target.getEmail().equalsIgnoreCase(adminEmail))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Administrators cannot deactivate their own account");
        if ("ADMIN".equalsIgnoreCase(target.getRole())) {
            var activeAdmins = userRepository.findEnabledByRoleForUpdate("ADMIN");
            if (activeAdmins.size() <= 1)
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "The last active administrator cannot be deactivated");
        }
        target.setEnabled(false);
        return toUserResponse(userRepository.save(target));
    }

    @Transactional(readOnly = true)
    public Page<AdminJobResponse> findJobs(int page, int size, String search,
                                           String status, Boolean removed, String sortBy, String direction) {
        Pageable pageable = pageable(page, size, sortBy, direction,
                "id", "title", "companyName", "status", "createdAt", "removed", "removedAt");
        Specification<Job> spec = (root, query, cb) -> {
            var predicate = cb.conjunction();
            if (search != null && !search.isBlank()) {
                String term = "%" + search.trim().toLowerCase(Locale.ROOT) + "%";
                predicate = cb.and(predicate, cb.or(
                        cb.like(cb.lower(root.get("title")), term),
                        cb.like(cb.lower(root.get("companyName")), term)));
            }
            if (status != null && !status.isBlank())
                predicate = cb.and(predicate, cb.equal(cb.upper(root.get("status")), status.trim().toUpperCase(Locale.ROOT)));
            if (removed != null)
                predicate = cb.and(predicate, cb.equal(root.get("removed"), removed));
            return predicate;
        };
        return jobRepository.findAll(spec, pageable).map(this::toAdminJobResponse);
    }

    @Transactional
    public void removeJob(Long jobId) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Job not found"));
        if (!job.isRemoved()) {
            job.setRemoved(true);
            job.setRemovedAt(LocalDateTime.now());
            jobRepository.save(job);
        }
    }

    @Transactional(readOnly = true)
    public PlatformStatisticsResponse getStatistics() {
        return new PlatformStatisticsResponse(
                userRepository.count(),
                userRepository.countByRoleIgnoreCase("CANDIDATE"),
                userRepository.countByRoleIgnoreCase("RECRUITER"),
                jobRepository.count(),
                jobRepository.countByStatusIgnoreCase("ACTIVE"),
                jobRepository.countByStatusIgnoreCase("CLOSED"),
                applicationRepository.count(),
                applicationRepository.countByStatusIgnoreCase("PENDING"),
                applicationRepository.countByStatusIgnoreCase("ACCEPTED"),
                applicationRepository.countByStatusIgnoreCase("REJECTED"));
    }

    private Pageable pageable(int page, int size, String sortBy, String direction, String... allowedSorts) {
        if (page < 0 || size < 1 || size > 100)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Page must be non-negative and size must be between 1 and 100");
        boolean allowed = java.util.Arrays.asList(allowedSorts).contains(sortBy);
        if (!allowed)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unsupported sort field");
        Sort sort = "desc".equalsIgnoreCase(direction)
                ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        return PageRequest.of(page, size, sort);
    }

    private AdminUserResponse toUserResponse(User user) {
        return new AdminUserResponse(user.getId(), user.getFullname(), user.getEmail(),
                user.getRole(), user.isEnabled(), user.getCreatedAt());
    }

    private AdminJobResponse toAdminJobResponse(Job job) {
        User recruiter = job.getRecruiter();
        return new AdminJobResponse(job.getId(), job.getTitle(), job.getCompanyName(),
                job.getStatus(), recruiter == null ? null : recruiter.getFullname(),
                recruiter == null ? null : recruiter.getEmail(), job.getCreatedAt(),
                job.isRemoved(), job.getRemovedAt());
    }
}
