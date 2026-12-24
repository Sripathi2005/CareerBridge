package com.careerbridge.repository;

import com.careerbridge.entity.JobEligibility;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface JobEligibilityRepository extends JpaRepository<JobEligibility, Long> {
    Optional<JobEligibility> findByJob_JobId(Long jobId);
}
