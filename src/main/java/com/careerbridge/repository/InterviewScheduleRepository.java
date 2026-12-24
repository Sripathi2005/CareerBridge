package com.careerbridge.repository;

import com.careerbridge.entity.InterviewSchedule;
import com.careerbridge.entity.ScheduleStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface InterviewScheduleRepository extends JpaRepository<InterviewSchedule, Long> {
    List<InterviewSchedule> findByApplication_ApplicationIdOrderByRound_RoundNumberAsc(Long applicationId);
    Page<InterviewSchedule> findByApplication_Student_StudentIdOrderByScheduledAtDesc(Long studentId, Pageable pageable);
    Page<InterviewSchedule> findAllByOrderByScheduledAtDesc(Pageable pageable);
    List<InterviewSchedule> findByApplication_Student_StudentIdAndScheduledAtAfterAndScheduleStatusInOrderByScheduledAtAsc(
            Long studentId, LocalDateTime after, List<ScheduleStatus> statuses);
    Optional<InterviewSchedule> findByScheduleIdAndApplication_Student_StudentId(Long scheduleId, Long studentId);
    boolean existsByApplication_ApplicationIdAndRound_RoundId(Long applicationId, Long roundId);
    boolean existsByRound_RoundId(Long roundId);
    long countByApplication_ApplicationId(Long applicationId);
}
