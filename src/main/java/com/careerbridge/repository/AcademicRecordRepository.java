package com.careerbridge.repository;

import com.careerbridge.entity.AcademicRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AcademicRecordRepository extends JpaRepository<AcademicRecord, Long> {
    Optional<AcademicRecord> findByStudent_StudentId(Long studentId);
    long countByIsVerifiedTrue();
    long countByIsVerifiedFalse();
}
