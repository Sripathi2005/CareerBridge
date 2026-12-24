package com.careerbridge.repository;

import com.careerbridge.entity.AcademicRecordAudit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AcademicRecordAuditRepository extends JpaRepository<AcademicRecordAudit, Long> {
    List<AcademicRecordAudit> findByStudent_StudentIdOrderByChangedAtDesc(Long studentId);
}
