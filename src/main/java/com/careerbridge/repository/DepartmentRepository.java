package com.careerbridge.repository;

import com.careerbridge.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DepartmentRepository extends JpaRepository<Department, Long> {
    Optional<Department> findByCodeIgnoreCase(String code);
    boolean existsByCodeIgnoreCase(String code);
    boolean existsByNameIgnoreCase(String name);
    boolean existsByCodeIgnoreCaseAndDepartmentIdNot(String code, Long departmentId);
    boolean existsByNameIgnoreCaseAndDepartmentIdNot(String name, Long departmentId);
}
