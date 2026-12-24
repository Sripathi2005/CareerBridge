package com.careerbridge.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "applications", uniqueConstraints = {
        @UniqueConstraint(name = "uq_applications_student_job", columnNames = {"student_id", "job_id"})
})
public class Application {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "application_id")
    private Long applicationId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "job_id", nullable = false)
    private JobPosting job;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "resume_id", nullable = false)
    private Resume resume;

    @Enumerated(EnumType.STRING)
    @Column(name = "application_status", nullable = false, length = 25)
    private ApplicationStatus applicationStatus = ApplicationStatus.APPLIED;

    @Enumerated(EnumType.STRING)
    @Column(name = "eligibility_result", nullable = false, length = 20)
    private EligibilityStatus eligibilityResult;

    @Column(name = "eligibility_reasons", columnDefinition = "TEXT")
    private String eligibilityReasons;

    @Column(name = "cgpa_at_apply", nullable = false, precision = 4, scale = 2)
    private BigDecimal cgpaAtApply;

    @Column(name = "active_backlogs_at_apply", nullable = false)
    private Integer activeBacklogsAtApply;

    @Column(name = "history_backlogs_at_apply", nullable = false)
    private Integer historyBacklogsAtApply;

    @Column(name = "academic_verified_at_apply", nullable = false)
    private Boolean academicVerifiedAtApply;

    @Column(name = "applied_at", nullable = false, updatable = false)
    private LocalDateTime appliedAt;

    @PrePersist
    protected void onCreate() {
        if (this.appliedAt == null) {
            this.appliedAt = LocalDateTime.now();
        }
    }

    public Long getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(Long applicationId) {
        this.applicationId = applicationId;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    public JobPosting getJob() {
        return job;
    }

    public void setJob(JobPosting job) {
        this.job = job;
    }

    public Resume getResume() {
        return resume;
    }

    public void setResume(Resume resume) {
        this.resume = resume;
    }

    public ApplicationStatus getApplicationStatus() {
        return applicationStatus;
    }

    public void setApplicationStatus(ApplicationStatus applicationStatus) {
        this.applicationStatus = applicationStatus;
    }

    public EligibilityStatus getEligibilityResult() {
        return eligibilityResult;
    }

    public void setEligibilityResult(EligibilityStatus eligibilityResult) {
        this.eligibilityResult = eligibilityResult;
    }

    public String getEligibilityReasons() {
        return eligibilityReasons;
    }

    public void setEligibilityReasons(String eligibilityReasons) {
        this.eligibilityReasons = eligibilityReasons;
    }

    public BigDecimal getCgpaAtApply() {
        return cgpaAtApply;
    }

    public void setCgpaAtApply(BigDecimal cgpaAtApply) {
        this.cgpaAtApply = cgpaAtApply;
    }

    public Integer getActiveBacklogsAtApply() {
        return activeBacklogsAtApply;
    }

    public void setActiveBacklogsAtApply(Integer activeBacklogsAtApply) {
        this.activeBacklogsAtApply = activeBacklogsAtApply;
    }

    public Integer getHistoryBacklogsAtApply() {
        return historyBacklogsAtApply;
    }

    public void setHistoryBacklogsAtApply(Integer historyBacklogsAtApply) {
        this.historyBacklogsAtApply = historyBacklogsAtApply;
    }

    public Boolean getAcademicVerifiedAtApply() {
        return academicVerifiedAtApply;
    }

    public void setAcademicVerifiedAtApply(Boolean academicVerifiedAtApply) {
        this.academicVerifiedAtApply = academicVerifiedAtApply;
    }

    public LocalDateTime getAppliedAt() {
        return appliedAt;
    }

    public void setAppliedAt(LocalDateTime appliedAt) {
        this.appliedAt = appliedAt;
    }
}
