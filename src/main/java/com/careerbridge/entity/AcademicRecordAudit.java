package com.careerbridge.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "academic_record_audit")
public class AcademicRecordAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "audit_id")
    private Long auditId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @Column(name = "old_cgpa", precision = 4, scale = 2)
    private BigDecimal oldCgpa;

    @Column(name = "new_cgpa", precision = 4, scale = 2)
    private BigDecimal newCgpa;

    @Column(name = "old_active_backlogs")
    private Integer oldActiveBacklogs;

    @Column(name = "new_active_backlogs")
    private Integer newActiveBacklogs;

    @Column(name = "old_history_backlogs")
    private Integer oldHistoryBacklogs;

    @Column(name = "new_history_backlogs")
    private Integer newHistoryBacklogs;

    @Column(name = "changed_at", nullable = false)
    private LocalDateTime changedAt;

    public Long getAuditId() {
        return auditId;
    }

    public void setAuditId(Long auditId) {
        this.auditId = auditId;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    public BigDecimal getOldCgpa() {
        return oldCgpa;
    }

    public void setOldCgpa(BigDecimal oldCgpa) {
        this.oldCgpa = oldCgpa;
    }

    public BigDecimal getNewCgpa() {
        return newCgpa;
    }

    public void setNewCgpa(BigDecimal newCgpa) {
        this.newCgpa = newCgpa;
    }

    public Integer getOldActiveBacklogs() {
        return oldActiveBacklogs;
    }

    public void setOldActiveBacklogs(Integer oldActiveBacklogs) {
        this.oldActiveBacklogs = oldActiveBacklogs;
    }

    public Integer getNewActiveBacklogs() {
        return newActiveBacklogs;
    }

    public void setNewActiveBacklogs(Integer newActiveBacklogs) {
        this.newActiveBacklogs = newActiveBacklogs;
    }

    public Integer getOldHistoryBacklogs() {
        return oldHistoryBacklogs;
    }

    public void setOldHistoryBacklogs(Integer oldHistoryBacklogs) {
        this.oldHistoryBacklogs = oldHistoryBacklogs;
    }

    public Integer getNewHistoryBacklogs() {
        return newHistoryBacklogs;
    }

    public void setNewHistoryBacklogs(Integer newHistoryBacklogs) {
        this.newHistoryBacklogs = newHistoryBacklogs;
    }

    public LocalDateTime getChangedAt() {
        return changedAt;
    }

    public void setChangedAt(LocalDateTime changedAt) {
        this.changedAt = changedAt;
    }
}
