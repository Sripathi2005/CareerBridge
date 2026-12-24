package com.careerbridge.repository;

import com.careerbridge.entity.InterviewResult;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface InterviewResultRepository extends JpaRepository<InterviewResult, Long> {
    Optional<InterviewResult> findBySchedule_ScheduleId(Long scheduleId);
}
