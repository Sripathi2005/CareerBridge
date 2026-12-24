package com.careerbridge.repository;

import com.careerbridge.entity.Certification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CertificationRepository extends JpaRepository<Certification, Long> {
    List<Certification> findByStudent_StudentIdOrderByIssueDateDesc(Long studentId);
    Optional<Certification> findByCertificationIdAndStudent_StudentId(Long certificationId, Long studentId);
}
