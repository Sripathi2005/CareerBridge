package com.careerbridge.repository;

import com.careerbridge.entity.Application;
import com.careerbridge.entity.ApplicationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface ApplicationRepository extends JpaRepository<Application, Long>, JpaSpecificationExecutor<Application> {
    Optional<Application> findByStudent_StudentIdAndJob_JobId(Long studentId, Long jobId);
    Optional<Application> findByApplicationIdAndStudent_StudentId(Long applicationId, Long studentId);
    boolean existsByStudent_StudentIdAndJob_JobId(Long studentId, Long jobId);
    boolean existsByJob_JobId(Long jobId);
    boolean existsByResume_ResumeId(Long resumeId);
    long countByJob_JobId(Long jobId);
    long countByApplicationStatus(ApplicationStatus status);
    long countByStudent_StudentId(Long studentId);
    long countByStudent_StudentIdAndApplicationStatus(Long studentId, ApplicationStatus status);
    Page<Application> findByStudent_StudentIdOrderByAppliedAtDesc(Long studentId, Pageable pageable);
    List<Application> findByStudent_StudentId(Long studentId);
    List<Application> findByJob_JobIdOrderByAppliedAtDesc(Long jobId);
}
