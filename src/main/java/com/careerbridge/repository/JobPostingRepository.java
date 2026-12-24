package com.careerbridge.repository;

import com.careerbridge.entity.JobPosting;
import com.careerbridge.entity.JobStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface JobPostingRepository extends JpaRepository<JobPosting, Long>, JpaSpecificationExecutor<JobPosting> {
    List<JobPosting> findByCompany_CompanyIdOrderByCreatedAtDesc(Long companyId);
    List<JobPosting> findByStatus(JobStatus status);
    long countByStatus(JobStatus status);
    long countByCompany_CompanyId(Long companyId);
}
