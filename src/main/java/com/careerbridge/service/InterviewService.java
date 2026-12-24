package com.careerbridge.service;

import com.careerbridge.entity.*;
import com.careerbridge.exception.BusinessRuleException;
import com.careerbridge.exception.ResourceNotFoundException;
import com.careerbridge.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class InterviewService {

    private final InterviewRoundRepository roundRepository;
    private final InterviewScheduleRepository scheduleRepository;
    private final InterviewResultRepository resultRepository;
    private final JobPostingRepository jobPostingRepository;
    private final ApplicationRepository applicationRepository;
    private final ApplicationService applicationService;
    private final NotificationService notificationService;

    public InterviewService(InterviewRoundRepository roundRepository,
                            InterviewScheduleRepository scheduleRepository,
                            InterviewResultRepository resultRepository,
                            JobPostingRepository jobPostingRepository,
                            ApplicationRepository applicationRepository,
                            ApplicationService applicationService,
                            NotificationService notificationService) {
        this.roundRepository = roundRepository;
        this.scheduleRepository = scheduleRepository;
        this.resultRepository = resultRepository;
        this.jobPostingRepository = jobPostingRepository;
        this.applicationRepository = applicationRepository;
        this.applicationService = applicationService;
        this.notificationService = notificationService;
    }

    @Transactional(readOnly = true)
    public List<InterviewRound> getRoundsForJob(Long jobId) {
        return roundRepository.findByJob_JobIdOrderByRoundNumberAsc(jobId);
    }

    @Transactional
    public InterviewRound createRound(Long jobId, Integer roundNumber, String roundName, String description) {
        JobPosting job = jobPostingRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job drive not found."));
        if (roundNumber == null || roundNumber < 1) {
            throw new BusinessRuleException("Round number must be 1 or greater.");
        }
        if (roundName == null || roundName.isBlank()) {
            throw new BusinessRuleException("Round name is required.");
        }
        if (roundRepository.existsByJob_JobIdAndRoundNumber(jobId, roundNumber)) {
            throw new BusinessRuleException("Round #" + roundNumber + " already exists for this job drive.");
        }
        InterviewRound round = new InterviewRound();
        round.setJob(job);
        round.setRoundNumber(roundNumber);
        round.setRoundName(roundName.trim());
        round.setDescription(description != null && !description.isBlank() ? description.trim() : null);
        return roundRepository.save(round);
    }

    @Transactional
    public void deleteRound(Long roundId) {
        InterviewRound round = roundRepository.findById(roundId)
                .orElseThrow(() -> new ResourceNotFoundException("Interview round not found."));
        if (scheduleRepository.existsByRound_RoundId(roundId)) {
            throw new BusinessRuleException("Cannot delete a round that already has scheduled interviews.");
        }
        roundRepository.delete(round);
    }

    /**
     * Schedules an interview for a SHORTLISTED or IN_PROCESS application.
     * Creating the first schedule automatically moves SHORTLISTED -> IN_PROCESS.
     */
    @Transactional
    public InterviewSchedule scheduleInterview(Long applicationId, Long roundId, LocalDateTime scheduledAt,
                                               InterviewMode mode, String locationOrLink, User officer) {
        Application app = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found."));
        InterviewRound round = roundRepository.findById(roundId)
                .orElseThrow(() -> new ResourceNotFoundException("Interview round not found."));

        if (!round.getJob().getJobId().equals(app.getJob().getJobId())) {
            throw new BusinessRuleException("Selected round does not belong to this application's job drive.");
        }
        if (app.getApplicationStatus() != ApplicationStatus.SHORTLISTED
                && app.getApplicationStatus() != ApplicationStatus.IN_PROCESS) {
            throw new BusinessRuleException(
                    "Interviews can only be scheduled for SHORTLISTED or IN_PROCESS applications.");
        }
        if (scheduleRepository.existsByApplication_ApplicationIdAndRound_RoundId(applicationId, roundId)) {
            throw new BusinessRuleException("This application already has a schedule for Round #" + round.getRoundNumber() + ".");
        }
        if (scheduledAt == null || locationOrLink == null || locationOrLink.isBlank() || mode == null) {
            throw new BusinessRuleException("Date/time, interview mode, and venue/link are required.");
        }

        InterviewSchedule schedule = new InterviewSchedule();
        schedule.setApplication(app);
        schedule.setRound(round);
        schedule.setScheduledAt(scheduledAt);
        schedule.setInterviewMode(mode);
        schedule.setLocationOrLink(locationOrLink.trim());
        schedule.setScheduleStatus(ScheduleStatus.SCHEDULED);
        schedule = scheduleRepository.save(schedule);

        // Move SHORTLISTED -> IN_PROCESS on first schedule
        if (app.getApplicationStatus() == ApplicationStatus.SHORTLISTED) {
            applicationService.changeStatus(applicationId, ApplicationStatus.IN_PROCESS, officer,
                    "Scheduled Round #" + round.getRoundNumber() + ": " + round.getRoundName());
        }

        notificationService.notifyUser(
                app.getStudent().getUser(),
                "Interview Scheduled: " + round.getRoundName(),
                app.getJob().getCompany().getCompanyName() + " (" + mode + ") on " + scheduledAt + " at " + locationOrLink.trim(),
                NotificationType.INTERVIEW_SCHEDULED,
                "INTERVIEW",
                schedule.getScheduleId()
        );
        return schedule;
    }

    @Transactional
    public InterviewSchedule reschedule(Long scheduleId, LocalDateTime scheduledAt,
                                        InterviewMode mode, String locationOrLink, ScheduleStatus status) {
        InterviewSchedule schedule = scheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new ResourceNotFoundException("Interview schedule not found."));
        schedule.setScheduledAt(scheduledAt);
        schedule.setInterviewMode(mode);
        schedule.setLocationOrLink(locationOrLink.trim());
        schedule.setScheduleStatus(status != null ? status : ScheduleStatus.RESCHEDULED);
        schedule = scheduleRepository.save(schedule);

        notificationService.notifyUser(
                schedule.getApplication().getStudent().getUser(),
                "Interview Updated: " + schedule.getRound().getRoundName(),
                schedule.getApplication().getJob().getCompany().getCompanyName()
                        + " schedule status is now " + schedule.getScheduleStatus() + " (" + scheduledAt + ").",
                NotificationType.INTERVIEW_SCHEDULED,
                "INTERVIEW",
                schedule.getScheduleId()
        );
        return schedule;
    }

    @Transactional
    public InterviewResult recordResult(Long scheduleId, InterviewOutcome outcome, String feedback, boolean publish) {
        InterviewSchedule schedule = scheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new ResourceNotFoundException("Interview schedule not found."));

        InterviewResult result = resultRepository.findBySchedule_ScheduleId(scheduleId)
                .orElseGet(() -> {
                    InterviewResult r = new InterviewResult();
                    r.setSchedule(schedule);
                    return r;
                });

        boolean wasPublished = Boolean.TRUE.equals(result.getIsPublished());
        result.setResult(outcome);
        result.setFeedback(feedback != null && !feedback.isBlank() ? feedback.trim() : null);
        result.setIsPublished(publish);
        result = resultRepository.save(result);

        if (outcome != InterviewOutcome.PENDING && schedule.getScheduleStatus() == ScheduleStatus.SCHEDULED) {
            schedule.setScheduleStatus(ScheduleStatus.COMPLETED);
            scheduleRepository.save(schedule);
        }

        if (publish && !wasPublished) {
            notificationService.notifyUser(
                    schedule.getApplication().getStudent().getUser(),
                    "Interview Result Published",
                    "Result for " + schedule.getRound().getRoundName() + " at "
                            + schedule.getApplication().getJob().getCompany().getCompanyName()
                            + " is now available: " + outcome + ".",
                    NotificationType.INTERVIEW_RESULT,
                    "INTERVIEW",
                    schedule.getScheduleId()
            );
        }
        return result;
    }

    @Transactional(readOnly = true)
    public Page<InterviewSchedule> getAllSchedules(Pageable pageable) {
        return scheduleRepository.findAllByOrderByScheduledAtDesc(pageable);
    }

    @Transactional(readOnly = true)
    public Page<InterviewSchedule> getStudentSchedules(Long studentId, Pageable pageable) {
        return scheduleRepository.findByApplication_Student_StudentIdOrderByScheduledAtDesc(studentId, pageable);
    }

    @Transactional(readOnly = true)
    public InterviewSchedule findScheduleById(Long scheduleId) {
        return scheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new ResourceNotFoundException("Interview schedule not found."));
    }

    @Transactional(readOnly = true)
    public List<InterviewSchedule> getUpcomingForStudent(Long studentId) {
        return scheduleRepository.findByApplication_Student_StudentIdAndScheduledAtAfterAndScheduleStatusInOrderByScheduledAtAsc(
                studentId, LocalDateTime.now(), List.of(ScheduleStatus.SCHEDULED, ScheduleStatus.RESCHEDULED));
    }
}
