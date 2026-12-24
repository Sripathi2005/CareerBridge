package com.careerbridge.service;

import com.careerbridge.entity.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class EligibilityServiceTest {

    private EligibilityService eligibilityService;
    private Department cse;
    private Department mech;
    private Student student;
    private AcademicRecord record;
    private JobPosting job;

    @BeforeEach
    void setUp() {
        eligibilityService = new EligibilityService();

        cse = new Department("CSE", "Computer Science");
        cse.setDepartmentId(1L);

        mech = new Department("MECH", "Mechanical");
        mech.setDepartmentId(5L);

        student = new Student();
        student.setStudentId(1L);
        student.setDepartment(cse);
        student.setGraduationYear(2026);

        record = new AcademicRecord();
        record.setCgpa(new BigDecimal("8.20"));
        record.setActiveBacklogs(0);
        record.setHistoryBacklogs(0);
        record.setTenthPercentage(new BigDecimal("88.00"));
        record.setTwelfthPercentage(new BigDecimal("85.00"));
        record.setIsVerified(true);

        JobEligibility criteria = new JobEligibility();
        criteria.setMinCgpa(new BigDecimal("7.00"));
        criteria.setMaxActiveBacklogs(0);
        criteria.setMaxHistoryBacklogs(1);
        criteria.setMinTenthPercentage(new BigDecimal("75.00"));
        criteria.setMinTwelfthPercentage(new BigDecimal("75.00"));

        job = new JobPosting();
        job.setJobId(1L);
        job.setGraduationYear(2026);
        job.setEligibleDepartments(Set.of(cse));
        job.setEligibility(criteria);
    }

    @Test
    void eligibleWhenAllCriteriaMet() {
        EligibilityResult res = eligibilityService.evaluate(student, record, job);
        assertThat(res.isEligible()).isTrue();
        assertThat(res.getReasons()).isEmpty();
    }

    @Test
    void emptyEligibleDepartmentsAllowsAllDepartments() {
        student.setDepartment(mech);
        job.setEligibleDepartments(Set.of());
        EligibilityResult res = eligibilityService.evaluate(student, record, job);
        assertThat(res.isEligible()).isTrue();
    }

    @Test
    void rejectsWhenAcademicRecordMissing() {
        EligibilityResult res = eligibilityService.evaluate(student, null, job);
        assertThat(res.isEligible()).isFalse();
        assertThat(res.getReasons()).anyMatch(r -> r.toLowerCase().contains("missing"));
    }

    @Test
    void rejectsWhenAcademicRecordUnverified() {
        record.setIsVerified(false);
        EligibilityResult res = eligibilityService.evaluate(student, record, job);
        assertThat(res.isEligible()).isFalse();
        assertThat(res.getReasons()).anyMatch(r -> r.toLowerCase().contains("verified"));
    }

    @Test
    void rejectsWhenCgpaBelowMinimum() {
        record.setCgpa(new BigDecimal("6.50"));
        EligibilityResult res = eligibilityService.evaluate(student, record, job);
        assertThat(res.isEligible()).isFalse();
        assertThat(res.getReasons()).containsExactly("Minimum CGPA required is 7.00; your CGPA is 6.50.");
    }

    @Test
    void rejectsWhenActiveBacklogsExceedMaximum() {
        record.setActiveBacklogs(2);
        EligibilityResult res = eligibilityService.evaluate(student, record, job);
        assertThat(res.isEligible()).isFalse();
        assertThat(res.getReasons()).anyMatch(r -> r.contains("active backlogs"));
    }

    @Test
    void rejectsWhenDepartmentNotEligible() {
        student.setDepartment(mech);
        EligibilityResult res = eligibilityService.evaluate(student, record, job);
        assertThat(res.isEligible()).isFalse();
        assertThat(res.getReasons()).anyMatch(r -> r.contains("MECH"));
    }

    @Test
    void rejectsWhenGraduationYearDoesNotMatch() {
        student.setGraduationYear(2025);
        EligibilityResult res = eligibilityService.evaluate(student, record, job);
        assertThat(res.isEligible()).isFalse();
        assertThat(res.getReasons()).anyMatch(r -> r.contains("graduation year"));
    }

    @Test
    void optionalCriteriaIgnoredWhenNullAndEnforcedWhenPresent() {
        record.setHistoryBacklogs(5);
        record.setTenthPercentage(new BigDecimal("60.00"));
        record.setTwelfthPercentage(new BigDecimal("58.00"));

        job.getEligibility().setMaxHistoryBacklogs(null);
        job.getEligibility().setMinTenthPercentage(null);
        job.getEligibility().setMinTwelfthPercentage(null);
        assertThat(eligibilityService.evaluate(student, record, job).isEligible()).isTrue();

        job.getEligibility().setMaxHistoryBacklogs(2);
        job.getEligibility().setMinTenthPercentage(new BigDecimal("70.00"));
        job.getEligibility().setMinTwelfthPercentage(new BigDecimal("70.00"));
        EligibilityResult res = eligibilityService.evaluate(student, record, job);
        assertThat(res.isEligible()).isFalse();
        assertThat(res.getReasons()).hasSize(3);
    }

    @Test
    void collectsAllFailureReasonsTogether() {
        student.setDepartment(mech);
        student.setGraduationYear(2027);
        record.setIsVerified(false);
        record.setCgpa(new BigDecimal("6.10"));
        record.setActiveBacklogs(2);
        record.setHistoryBacklogs(4);
        record.setTenthPercentage(new BigDecimal("65.00"));
        record.setTwelfthPercentage(new BigDecimal("62.00"));

        EligibilityResult res = eligibilityService.evaluate(student, record, job);
        assertThat(res.isEligible()).isFalse();
        assertThat(res.getReasons()).hasSize(8);
    }
}
