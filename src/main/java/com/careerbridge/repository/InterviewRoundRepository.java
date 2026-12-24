package com.careerbridge.repository;

import com.careerbridge.entity.InterviewRound;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InterviewRoundRepository extends JpaRepository<InterviewRound, Long> {
    List<InterviewRound> findByJob_JobIdOrderByRoundNumberAsc(Long jobId);
    Optional<InterviewRound> findByJob_JobIdAndRoundNumber(Long jobId, Integer roundNumber);
    boolean existsByJob_JobIdAndRoundNumber(Long jobId, Integer roundNumber);
}
