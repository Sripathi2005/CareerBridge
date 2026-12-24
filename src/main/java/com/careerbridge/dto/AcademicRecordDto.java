package com.careerbridge.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public class AcademicRecordDto {

    @NotNull(message = "CGPA is required")
    @DecimalMin(value = "0.00", message = "CGPA must be at least 0.00")
    @DecimalMax(value = "10.00", message = "CGPA cannot exceed 10.00")
    @Digits(integer = 2, fraction = 2, message = "CGPA can have at most 2 decimal places")
    private BigDecimal cgpa;

    @NotNull(message = "Active backlogs count is required")
    @Min(value = 0, message = "Active backlogs cannot be negative")
    private Integer activeBacklogs = 0;

    @NotNull(message = "History backlogs count is required")
    @Min(value = 0, message = "History backlogs cannot be negative")
    private Integer historyBacklogs = 0;

    @NotNull(message = "10th percentage is required")
    @DecimalMin(value = "0.00", message = "10th percentage must be at least 0.00")
    @DecimalMax(value = "100.00", message = "10th percentage cannot exceed 100.00")
    @Digits(integer = 3, fraction = 2, message = "10th percentage can have at most 2 decimal places")
    private BigDecimal tenthPercentage;

    @NotNull(message = "12th percentage is required")
    @DecimalMin(value = "0.00", message = "12th percentage must be at least 0.00")
    @DecimalMax(value = "100.00", message = "12th percentage cannot exceed 100.00")
    @Digits(integer = 3, fraction = 2, message = "12th percentage can have at most 2 decimal places")
    private BigDecimal twelfthPercentage;

    public BigDecimal getCgpa() {
        return cgpa;
    }

    public void setCgpa(BigDecimal cgpa) {
        this.cgpa = cgpa;
    }

    public Integer getActiveBacklogs() {
        return activeBacklogs;
    }

    public void setActiveBacklogs(Integer activeBacklogs) {
        this.activeBacklogs = activeBacklogs;
    }

    public Integer getHistoryBacklogs() {
        return historyBacklogs;
    }

    public void setHistoryBacklogs(Integer historyBacklogs) {
        this.historyBacklogs = historyBacklogs;
    }

    public BigDecimal getTenthPercentage() {
        return tenthPercentage;
    }

    public void setTenthPercentage(BigDecimal tenthPercentage) {
        this.tenthPercentage = tenthPercentage;
    }

    public BigDecimal getTwelfthPercentage() {
        return twelfthPercentage;
    }

    public void setTwelfthPercentage(BigDecimal twelfthPercentage) {
        this.twelfthPercentage = twelfthPercentage;
    }
}
