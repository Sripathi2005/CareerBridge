package com.careerbridge.service;

import com.careerbridge.entity.AcademicRecord;
import com.careerbridge.entity.Department;
import com.careerbridge.entity.JobEligibility;
import com.careerbridge.entity.JobPosting;
import com.careerbridge.entity.Student;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Pure, unit-testable eligibility evaluation engine.
 * Reads all thresholds strictly from the database entities (nothing hardcoded)
 * and collects ALL failed checks rather than stopping at the first failure.
 */
@Service
public class EligibilityService {

    public EligibilityResult evaluate(Student student, AcademicRecord record, JobPosting job) {
        List<String> reasons = new ArrayList<>();

        if (job == null) {
            reasons.add("Job drive does not exist.");
            return new EligibilityResult(false, reasons);
        }
        if (student == null) {
            reasons.add("Student profile does not exist.");
            return new EligibilityResult(false, reasons);
        }

        // 1. Academic record exists and is verified
        if (record == null) {
            reasons.add("Academic record is missing. Please submit your academic details.");
        } else if (!Boolean.TRUE.equals(record.getIsVerified())) {
            reasons.add("Your academic record has not yet been verified by the Placement Officer.");
        }

        // 2. Graduation year check
        if (!student.getGraduationYear().equals(job.getGraduationYear())) {
            reasons.add("Required graduation year is " + job.getGraduationYear()
                    + "; your graduation year is " + student.getGraduationYear() + ".");
        }

        // 3. Eligible departments (empty set means ALL departments are eligible)
        Set<Department> eligibleDepartments = job.getEligibleDepartments();
        if (eligibleDepartments != null && !eligibleDepartments.isEmpty()) {
            boolean deptAllowed = eligibleDepartments.stream()
                    .anyMatch(d -> d.getDepartmentId() != null
                            && student.getDepartment() != null
                            && d.getDepartmentId().equals(student.getDepartment().getDepartmentId()));
            if (!deptAllowed) {
                String allowedCodes = eligibleDepartments.stream()
                        .map(Department::getCode)
                        .sorted()
                        .collect(Collectors.joining(", "));
                String studentCode = student.getDepartment() != null ? student.getDepartment().getCode() : "N/A";
                reasons.add("Eligible departments are [" + allowedCodes + "]; your department is " + studentCode + ".");
            }
        }

        // 4–7. Academic thresholds (evaluated whenever record exists so student sees ALL reasons)
        JobEligibility criteria = job.getEligibility();
        if (record != null && criteria != null) {
            if (criteria.getMinCgpa() != null && record.getCgpa().compareTo(criteria.getMinCgpa()) < 0) {
                reasons.add("Minimum CGPA required is " + criteria.getMinCgpa().toPlainString()
                        + "; your CGPA is " + record.getCgpa().toPlainString() + ".");
            }

            if (criteria.getMaxActiveBacklogs() != null && record.getActiveBacklogs() > criteria.getMaxActiveBacklogs()) {
                reasons.add("Maximum active backlogs allowed is " + criteria.getMaxActiveBacklogs()
                        + "; you have " + record.getActiveBacklogs() + ".");
            }

            if (criteria.getMaxHistoryBacklogs() != null && record.getHistoryBacklogs() > criteria.getMaxHistoryBacklogs()) {
                reasons.add("Maximum history backlogs allowed is " + criteria.getMaxHistoryBacklogs()
                        + "; you have " + record.getHistoryBacklogs() + ".");
            }

            if (criteria.getMinTenthPercentage() != null
                    && record.getTenthPercentage().compareTo(criteria.getMinTenthPercentage()) < 0) {
                reasons.add("Minimum 10th percentage required is " + criteria.getMinTenthPercentage().toPlainString()
                        + "%; yours is " + record.getTenthPercentage().toPlainString() + "%.");
            }

            if (criteria.getMinTwelfthPercentage() != null
                    && record.getTwelfthPercentage().compareTo(criteria.getMinTwelfthPercentage()) < 0) {
                reasons.add("Minimum 12th percentage required is " + criteria.getMinTwelfthPercentage().toPlainString()
                        + "%; yours is " + record.getTwelfthPercentage().toPlainString() + "%.");
            }
        }

        return new EligibilityResult(reasons.isEmpty(), reasons);
    }
}
