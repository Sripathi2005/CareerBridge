package com.careerbridge.repository;

import com.careerbridge.entity.Resume;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ResumeRepository extends JpaRepository<Resume, Long> {
    List<Resume> findByStudent_StudentIdOrderByIsPrimaryDescUploadedAtDesc(Long studentId);
    Optional<Resume> findByResumeIdAndStudent_StudentId(Long resumeId, Long studentId);
    Optional<Resume> findByStudent_StudentIdAndIsPrimaryTrue(Long studentId);
    long countByStudent_StudentId(Long studentId);
}
