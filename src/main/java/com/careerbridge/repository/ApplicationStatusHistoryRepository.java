package com.careerbridge.repository;

import com.careerbridge.entity.ApplicationStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ApplicationStatusHistoryRepository extends JpaRepository<ApplicationStatusHistory, Long> {
    List<ApplicationStatusHistory> findByApplication_ApplicationIdOrderByChangedAtDescHistoryIdDesc(Long applicationId);
    List<ApplicationStatusHistory> findTop10ByOrderByChangedAtDescHistoryIdDesc();
}
