package com.HireHub.repository;

import com.HireHub.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

import java.util.Optional;
@Repository
public interface UserRepository extends JpaRepository<User,Long>, JpaSpecificationExecutor<User> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);

    long countByRoleIgnoreCase(String role);

    long countByRoleIgnoreCaseAndEnabledTrue(String role);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from User u where upper(u.role) = upper(:role) and u.enabled = true")
    List<User> findEnabledByRoleForUpdate(@Param("role") String role);

}
