package com.careerbridge.service;

import com.careerbridge.entity.*;
import com.careerbridge.exception.AccessForbiddenException;
import com.careerbridge.exception.BusinessRuleException;
import com.careerbridge.exception.ResourceNotFoundException;
import com.careerbridge.repository.*;
import jakarta.persistence.criteria.Predicate;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final ApplicationStatusHistoryRepository historyRepository;
    private final JobPostingRepository jobPostingRepository;
    private final AcademicRecordRepository academicRecordRepository;
    private final ResumeRepository resumeRepository;
    private final EligibilityService eligibilityService;
    private final NotificationService notificationService;

    public ApplicationService(ApplicationRepository applicationRepository,
                              ApplicationStatusHistoryRepository historyRepository,
                              JobPostingRepository jobPostingRepository,
                              AcademicRecordRepository academicRecordRepository,
                              ResumeRepository resumeRepository,
                              EligibilityService eligibilityService,
                              NotificationService notificationService) {
        this.applicationRepository = applicationRepository;
        this.historyRepository = historyRepository;
        this.jobPostingRepository = jobPostingRepository;
        this.academicRecordRepository = academicRecordRepository;
        this.resumeRepository = resumeRepository;
        this.eligibilityService = eligibilityService;
        this.notificationService = notificationService;
    }

    /**
     * Single transactional application submission with full eligibility snapshot.
     * Re-checks all invariants server-side and relies on the DB unique constraint
     * for duplicate protection.
     */
    @Transactional
    public Application submitApplication(Student student, Long jobId, Long resumeId) {
        JobPosting job = jobPostingRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job drive not found."));

        if (job.getStatus() != JobStatus.PUBLISHED) {
            throw new BusinessRuleException("This job drive is not open for applications.");
        }
        if (job.getApplicationDeadline().isBefore(LocalDateTime.now())) {
            throw new BusinessRuleException("The application deadline for this drive has passed.");
        }
        if (student.getUser().getAccountStatus() != AccountStatus.ACTIVE) {
            throw new BusinessRuleException("Your account must be ACTIVE to apply.");
        }
        if (applicationRepository.existsByStudent_StudentIdAndJob_JobId(student.getStudentId(), jobId)) {
            throw new BusinessRuleException("You have already applied to this job drive.");
        }

        AcademicRecord record = academicRecordRepository.findByStudent_StudentId(student.getStudentId()).orElse(null);
        EligibilityResult eligibility = eligibilityService.evaluate(student, record, job);
        if (!eligibility.isEligible()) {
            throw new BusinessRuleException("You are not eligible for this drive: " + eligibility.getReasonsSummary());
        }

        Resume resume = resumeRepository.findByResumeIdAndStudent_StudentId(resumeId, student.getStudentId())
                .orElseThrow(() -> new BusinessRuleException("Please select one of your own uploaded resumes."));

        Application app = new Application();
        app.setStudent(student);
        app.setJob(job);
        app.setResume(resume);
        app.setApplicationStatus(ApplicationStatus.APPLIED);
        app.setEligibilityResult(EligibilityStatus.ELIGIBLE);
        app.setEligibilityReasons(null);
        app.setCgpaAtApply(record.getCgpa());
        app.setActiveBacklogsAtApply(record.getActiveBacklogs());
        app.setHistoryBacklogsAtApply(record.getHistoryBacklogs());
        app.setAcademicVerifiedAtApply(Boolean.TRUE.equals(record.getIsVerified()));

        try {
            app = applicationRepository.saveAndFlush(app);
        } catch (DataIntegrityViolationException ex) {
            throw new BusinessRuleException("You have already applied to this job drive.");
        }

        ApplicationStatusHistory history = new ApplicationStatusHistory();
        history.setApplication(app);
        history.setOldStatus(null);
        history.setNewStatus(ApplicationStatus.APPLIED);
        history.setChangedBy(student.getUser());
        history.setRemarks("Application submitted by student");
        historyRepository.save(history);

        notificationService.notifyUser(
                student.getUser(),
                "Application Submitted",
                "Your application for " + job.getJobTitle() + " at " + job.getCompany().getCompanyName() + " has been received.",
                NotificationType.APPLICATION_STATUS,
                "APPLICATION",
                app.getApplicationId()
        );
        return app;
    }

    /**
     * Single entry point for all application status changes.
     * Validates the state machine transition, updates the row, writes the status
     * history audit row (with acting user), and sends a notification.
     */
    @Transactional
    public Application changeStatus(Long applicationId, ApplicationStatus newStatus, User changedBy, String remarks) {
        Application app = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found."));

        ApplicationStatus oldStatus = app.getApplicationStatus();
        ApplicationStatusTransitionValidator.validate(oldStatus, newStatus);

        app.setApplicationStatus(newStatus);
        app = applicationRepository.save(app);

        ApplicationStatusHistory history = new ApplicationStatusHistory();
        history.setApplication(app);
        history.setOldStatus(oldStatus);
        history.setNewStatus(newStatus);
        history.setChangedBy(changedBy);
        history.setRemarks(remarks != null && !remarks.isBlank() ? remarks.trim() : null);
        historyRepository.save(history);

        notificationService.notifyUser(
                app.getStudent().getUser(),
                "Application Status Updated",
                "Your application for " + app.getJob().getJobTitle() + " at "
                        + app.getJob().getCompany().getCompanyName()
                        + " moved from " + oldStatus + " to " + newStatus + ".",
                NotificationType.APPLICATION_STATUS,
                "APPLICATION",
                app.getApplicationId()
        );
        return app;
    }

    @Transactional
    public Application withdrawByStudent(Student student, Long applicationId, String remarks) {
        Application app = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found."));

        if (!app.getStudent().getStudentId().equals(student.getStudentId())) {
            throw new AccessForbiddenException("You cannot withdraw another student's application.");
        }
        if (app.getApplicationStatus() != ApplicationStatus.APPLIED
                && app.getApplicationStatus() != ApplicationStatus.SHORTLISTED) {
            throw new BusinessRuleException("Applications can only be withdrawn while APPLIED or SHORTLISTED.");
        }
        if (app.getJob().getApplicationDeadline().isBefore(LocalDateTime.now())) {
            throw new BusinessRuleException("Cannot withdraw after the application deadline has passed.");
        }
        return changeStatus(applicationId, ApplicationStatus.WITHDRAWN, student.getUser(),
                (remarks == null || remarks.isBlank()) ? "Withdrawn by student" : remarks);
    }

    @Transactional(readOnly = true)
    public Page<Application> getOfficerApplications(Long companyId, Long jobId, ApplicationStatus status, Pageable pageable) {
        Specification<Application> spec = (root, cq, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (companyId != null) {
                predicates.add(cb.equal(root.get("job").get("company").get("companyId"), companyId));
            }
            if (jobId != null) {
                predicates.add(cb.equal(root.get("job").get("jobId"), jobId));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("applicationStatus"), status));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return applicationRepository.findAll(spec, pageable);
    }

    @Transactional(readOnly = true)
    public Page<Application> getStudentApplications(Long studentId, Pageable pageable) {
        return applicationRepository.findByStudent_StudentIdOrderByAppliedAtDesc(studentId, pageable);
    }

    @Transactional(readOnly = true)
    public Application getApplicationForStudent(Long applicationId, Long studentId) {
        return applicationRepository.findByApplicationIdAndStudent_StudentId(applicationId, studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found."));
    }

    @Transactional(readOnly = true)
    public Application findById(Long applicationId) {
        return applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found."));
    }

    @Transactional(readOnly = true)
    public List<ApplicationStatusHistory> getHistory(Long applicationId) {
        return historyRepository.findByApplication_ApplicationIdOrderByChangedAtDescHistoryIdDesc(applicationId);
    }
}
