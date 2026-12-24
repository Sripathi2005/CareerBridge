package com.careerbridge.repository;

import com.careerbridge.entity.RoleName;
import com.careerbridge.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByRole_RoleName(RoleName roleName);
    long countByRole_RoleName(RoleName roleName);
}
