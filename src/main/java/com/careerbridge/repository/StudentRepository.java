package com.careerbridge.repository;

import com.careerbridge.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long>, JpaSpecificationExecutor<Student> {
    Optional<Student> findByUser_UserId(Long userId);
    Optional<Student> findByUser_EmailIgnoreCase(String email);
    Optional<Student> findByRegisterNumberIgnoreCase(String registerNumber);
    boolean existsByRegisterNumberIgnoreCase(String registerNumber);
    boolean existsByRegisterNumberIgnoreCaseAndStudentIdNot(String registerNumber, Long studentId);
    long countByDepartment_DepartmentId(Long departmentId);
    List<Student> findByGraduationYear(Integer graduationYear);
}
