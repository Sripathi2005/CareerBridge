package com.careerbridge.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "job_eligibility")
public class JobEligibility {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "eligibility_id")
    private Long eligibilityId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "job_id", nullable = false, unique = true)
    private JobPosting job;

    @Column(name = "min_cgpa", nullable = false, precision = 4, scale = 2)
    private BigDecimal minCgpa = BigDecimal.ZERO;

    @Column(name = "max_active_backlogs", nullable = false)
    private Integer maxActiveBacklogs = 0;

    @Column(name = "max_history_backlogs")
    private Integer maxHistoryBacklogs;

    @Column(name = "min_tenth_percentage", precision = 5, scale = 2)
    private BigDecimal minTenthPercentage;

    @Column(name = "min_twelfth_percentage", precision = 5, scale = 2)
    private BigDecimal minTwelfthPercentage;

    public Long getEligibilityId() {
        return eligibilityId;
    }

    public void setEligibilityId(Long eligibilityId) {
        this.eligibilityId = eligibilityId;
    }

    public JobPosting getJob() {
        return job;
    }

    public void setJob(JobPosting job) {
        this.job = job;
    }

    public BigDecimal getMinCgpa() {
        return minCgpa;
    }

    public void setMinCgpa(BigDecimal minCgpa) {
        this.minCgpa = minCgpa;
    }

    public Integer getMaxActiveBacklogs() {
        return maxActiveBacklogs;
    }

    public void setMaxActiveBacklogs(Integer maxActiveBacklogs) {
        this.maxActiveBacklogs = maxActiveBacklogs;
    }

    public Integer getMaxHistoryBacklogs() {
        return maxHistoryBacklogs;
    }

    public void setMaxHistoryBacklogs(Integer maxHistoryBacklogs) {
        this.maxHistoryBacklogs = maxHistoryBacklogs;
    }

    public BigDecimal getMinTenthPercentage() {
        return minTenthPercentage;
    }

    public void setMinTenthPercentage(BigDecimal minTenthPercentage) {
        this.minTenthPercentage = minTenthPercentage;
    }

    public BigDecimal getMinTwelfthPercentage() {
        return minTwelfthPercentage;
    }

    public void setMinTwelfthPercentage(BigDecimal minTwelfthPercentage) {
        this.minTwelfthPercentage = minTwelfthPercentage;
    }
}
