package com.careerbridge.dto;

import com.careerbridge.entity.EmploymentType;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

public class JobPostingDto {

    private Long jobId;

    @NotNull(message = "Company is required")
    private Long companyId;

    @NotBlank(message = "Job title is required")
    @Size(max = 150)
    private String jobTitle;

    @NotBlank(message = "Job description is required")
    private String jobDescription;

    @NotBlank(message = "Job location is required")
    @Size(max = 150)
    private String jobLocation;

    @NotNull(message = "Employment type is required")
    private EmploymentType employmentType;

    @NotNull(message = "Minimum package (LPA) is required")
    @DecimalMin(value = "0.00", message = "Minimum package cannot be negative")
    private BigDecimal packageMin;

    @NotNull(message = "Maximum package (LPA) is required")
    @DecimalMin(value = "0.00", message = "Maximum package cannot be negative")
    private BigDecimal packageMax;

    @NotNull(message = "Graduation year is required")
    @Min(value = 2000)
    @Max(value = 2100)
    private Integer graduationYear;

    @NotNull(message = "Application deadline is required")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime applicationDeadline;

    // Eligibility tab fields
    @NotNull(message = "Minimum CGPA is required")
    @DecimalMin(value = "0.00", message = "Minimum CGPA must be between 0 and 10")
    @DecimalMax(value = "10.00", message = "Minimum CGPA must be between 0 and 10")
    private BigDecimal minCgpa = BigDecimal.ZERO;

    @NotNull(message = "Max active backlogs is required")
    @Min(value = 0, message = "Max active backlogs cannot be negative")
    private Integer maxActiveBacklogs = 0;

    @Min(value = 0, message = "Max history backlogs cannot be negative")
    private Integer maxHistoryBacklogs;

    @DecimalMin(value = "0.00", message = "10th % must be between 0 and 100")
    @DecimalMax(value = "100.00", message = "10th % must be between 0 and 100")
    private BigDecimal minTenthPercentage;

    @DecimalMin(value = "0.00", message = "12th % must be between 0 and 100")
    @DecimalMax(value = "100.00", message = "12th % must be between 0 and 100")
    private BigDecimal minTwelfthPercentage;

    private Set<Long> eligibleDepartmentIds = new HashSet<>();
    private Set<Long> requiredSkillIds = new HashSet<>();

    public Long getJobId() {
        return jobId;
    }

    public void setJobId(Long jobId) {
        this.jobId = jobId;
    }

    public Long getCompanyId() {
        return companyId;
    }

    public void setCompanyId(Long companyId) {
        this.companyId = companyId;
    }

    public String getJobTitle() {
        return jobTitle;
    }

    public void setJobTitle(String jobTitle) {
        this.jobTitle = jobTitle;
    }

    public String getJobDescription() {
        return jobDescription;
    }

    public void setJobDescription(String jobDescription) {
        this.jobDescription = jobDescription;
    }

    public String getJobLocation() {
        return jobLocation;
    }

    public void setJobLocation(String jobLocation) {
        this.jobLocation = jobLocation;
    }

    public EmploymentType getEmploymentType() {
        return employmentType;
    }

    public void setEmploymentType(EmploymentType employmentType) {
        this.employmentType = employmentType;
    }

    public BigDecimal getPackageMin() {
        return packageMin;
    }

    public void setPackageMin(BigDecimal packageMin) {
        this.packageMin = packageMin;
    }

    public BigDecimal getPackageMax() {
        return packageMax;
    }

    public void setPackageMax(BigDecimal packageMax) {
        this.packageMax = packageMax;
    }

    public Integer getGraduationYear() {
        return graduationYear;
    }

    public void setGraduationYear(Integer graduationYear) {
        this.graduationYear = graduationYear;
    }

    public LocalDateTime getApplicationDeadline() {
        return applicationDeadline;
    }

    public void setApplicationDeadline(LocalDateTime applicationDeadline) {
        this.applicationDeadline = applicationDeadline;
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

    public Set<Long> getEligibleDepartmentIds() {
        return eligibleDepartmentIds;
    }

    public void setEligibleDepartmentIds(Set<Long> eligibleDepartmentIds) {
        this.eligibleDepartmentIds = eligibleDepartmentIds;
    }

    public Set<Long> getRequiredSkillIds() {
        return requiredSkillIds;
    }

    public void setRequiredSkillIds(Set<Long> requiredSkillIds) {
        this.requiredSkillIds = requiredSkillIds;
    }
}
