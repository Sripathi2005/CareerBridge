package com.careerbridge.integration;

import com.careerbridge.dto.AcademicRecordDto;
import com.careerbridge.dto.JobPostingDto;
import com.careerbridge.dto.StudentRegistrationDto;
import com.careerbridge.entity.*;
import com.careerbridge.exception.AccessForbiddenException;
import com.careerbridge.exception.BusinessRuleException;
import com.careerbridge.repository.*;
import com.careerbridge.service.*;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * End-to-end service & MVC integration tests against real careerbridge_test_db
 * with transactional rollback after each test.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Tag("integration")
@Transactional
class WorkflowIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private AuthService authService;
    @Autowired private StudentService studentService;
    @Autowired private JobPostingService jobPostingService;
    @Autowired private ApplicationService applicationService;
    @Autowired private InterviewService interviewService;
    @Autowired private OfferService offerService;
    @Autowired private DepartmentRepository departmentRepository;
    @Autowired private CompanyRepository companyRepository;
    @Autowired private StudentRepository studentRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private ApplicationRepository applicationRepository;
    @Autowired private OfferRepository offerRepository;
    @Autowired private NotificationRepository notificationRepository;

    @Test
    void registrationAlwaysCreatesActiveStudentRoleAndRejectsDuplicates() {
        Department cse = departmentRepository.findByCodeIgnoreCase("CSE").orElseThrow();
        StudentRegistrationDto dto = new StudentRegistrationDto();
        dto.setFullName("Test Student");
        dto.setEmail("integration.test@college.edu");
        dto.setPassword("Password@123");
        dto.setConfirmPassword("Password@123");
        dto.setRegisterNumber("CS2026999");
        dto.setDepartmentId(cse.getDepartmentId());
        dto.setGraduationYear(2026);

        Student saved = authService.registerStudent(dto);
        assertThat(saved.getUser().getRole().getRoleName()).isEqualTo(RoleName.STUDENT);
        assertThat(saved.getUser().getAccountStatus()).isEqualTo(AccountStatus.ACTIVE);

        // Duplicate email rejected
        assertThatThrownBy(() -> authService.registerStudent(dto))
                .isInstanceOf(BusinessRuleException.class);

        // Duplicate register number rejected
        dto.setEmail("another.unique@college.edu");
        assertThatThrownBy(() -> authService.registerStudent(dto))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void publicRegistrationIgnoresForgedRoleParameter() throws Exception {
        Department cse = departmentRepository.findByCodeIgnoreCase("CSE").orElseThrow();
        mockMvc.perform(post("/auth/register").with(csrf())
                        .param("fullName", "Role Forge Attempt")
                        .param("email", "forge@college.edu")
                        .param("password", "Password@123")
                        .param("confirmPassword", "Password@123")
                        .param("registerNumber", "CS2026888")
                        .param("departmentId", String.valueOf(cse.getDepartmentId()))
                        .param("graduationYear", "2026")
                        .param("role", "PLACEMENT_OFFICER"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/auth/login"));

        User created = userRepository.findByEmailIgnoreCase("forge@college.edu").orElseThrow();
        assertThat(created.getRole().getRoleName()).isEqualTo(RoleName.STUDENT);
    }

    @Test
    void updatingAcademicRecordResetsVerificationStatus() {
        Student ananya = studentRepository.findByRegisterNumberIgnoreCase("CS2026001").orElseThrow();
        AcademicRecordDto dto = new AcademicRecordDto();
        dto.setCgpa(new BigDecimal("9.30"));
        dto.setActiveBacklogs(0);
        dto.setHistoryBacklogs(0);
        dto.setTenthPercentage(new BigDecimal("95.40"));
        dto.setTwelfthPercentage(new BigDecimal("94.20"));

        AcademicRecord updated = studentService.saveAcademicRecordByStudent(ananya, dto);
        assertThat(updated.getIsVerified()).isFalse();
        assertThat(updated.getVerifiedBy()).isNull();
    }

    @Test
    void jobLifecycleCreatePublishCloseAndRejectInvalidPackageRange() {
        User officer = userRepository.findByEmailIgnoreCase("officer@careerbridge.edu").orElseThrow();
        Company company = companyRepository.findAll().get(0);

        JobPostingDto badDto = new JobPostingDto();
        badDto.setCompanyId(company.getCompanyId());
        badDto.setJobTitle("Invalid Package Role");
        badDto.setJobDescription("Test");
        badDto.setJobLocation("Bengaluru");
        badDto.setEmploymentType(EmploymentType.FULL_TIME);
        badDto.setPackageMin(new BigDecimal("15.00"));
        badDto.setPackageMax(new BigDecimal("10.00"));
        badDto.setGraduationYear(2026);
        badDto.setApplicationDeadline(LocalDateTime.now().plusDays(30));
        badDto.setMinCgpa(new BigDecimal("7.00"));
        badDto.setMaxActiveBacklogs(0);

        assertThatThrownBy(() -> jobPostingService.createDraft(badDto, officer))
                .isInstanceOf(BusinessRuleException.class);

        badDto.setPackageMax(new BigDecimal("20.00"));
        JobPosting draft = jobPostingService.createDraft(badDto, officer);
        assertThat(draft.getStatus()).isEqualTo(JobStatus.DRAFT);

        JobPosting published = jobPostingService.publish(draft.getJobId());
        assertThat(published.getStatus()).isEqualTo(JobStatus.PUBLISHED);

        JobPosting closed = jobPostingService.close(draft.getJobId());
        assertThat(closed.getStatus()).isEqualTo(JobStatus.CLOSED);
    }

    @Test
    void applicationSubmissionSnapshotHistoryDuplicateExpiredIneligibleAndUnverified() {
        User officer = userRepository.findByEmailIgnoreCase("officer@careerbridge.edu").orElseThrow();
        // Unverified student cannot apply
        Student meera = studentRepository.findByRegisterNumberIgnoreCase("CS2026002").orElseThrow();
        assertThatThrownBy(() -> applicationService.submitApplication(meera, 1L, 1L))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("verified");

        // Verified eligible student (Ananya, CS2026001) applying to job #3 (Infosys, open to all depts)
        Student ananya = studentRepository.findByRegisterNumberIgnoreCase("CS2026001").orElseThrow();
        long notifBefore = notificationRepository.countByUser_UserIdAndIsReadFalse(ananya.getUser().getUserId());
        Application app = applicationService.submitApplication(ananya, 3L, 1L);
        assertThat(app.getCgpaAtApply()).isEqualByComparingTo("9.24");
        assertThat(app.getAcademicVerifiedAtApply()).isTrue();
        assertThat(applicationService.getHistory(app.getApplicationId())).hasSize(1);
        assertThat(notificationRepository.countByUser_UserIdAndIsReadFalse(ananya.getUser().getUserId()))
                .isEqualTo(notifBefore + 1);

        // Duplicate rejected
        assertThatThrownBy(() -> applicationService.submitApplication(ananya, 3L, 1L))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("already applied");

        // Expired job #7 rejected
        assertThatThrownBy(() -> applicationService.submitApplication(ananya, 7L, 1L))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("deadline");

        // Shortlist -> schedule first interview moves SHORTLISTED -> IN_PROCESS
        applicationService.changeStatus(app.getApplicationId(), ApplicationStatus.SHORTLISTED, officer, "Passed filter");
        List<InterviewRound> rounds = interviewService.getRoundsForJob(3L);
        InterviewSchedule schedule = interviewService.scheduleInterview(
                app.getApplicationId(), rounds.get(0).getRoundId(),
                LocalDateTime.now().plusDays(5), InterviewMode.ONLINE, "https://meet.example/test", officer);
        Application refreshed = applicationRepository.findById(app.getApplicationId()).orElseThrow();
        assertThat(refreshed.getApplicationStatus()).isEqualTo(ApplicationStatus.IN_PROCESS);

        // Record unpublished result -> hidden flag stays false
        InterviewResult result = interviewService.recordResult(schedule.getScheduleId(), InterviewOutcome.PASSED, "Strong", false);
        assertThat(result.getIsPublished()).isFalse();

        // Status history recorded every transition (APPLIED, SHORTLISTED, IN_PROCESS)
        assertThat(applicationService.getHistory(app.getApplicationId())).hasSize(3);
    }

    @Test
    void studentCanWithdrawAppliedBeforeDeadlineAndCannotWithdrawAfterSelected() {
        Student karthik = studentRepository.findByRegisterNumberIgnoreCase("CS2026003").orElseThrow();
        // Application #7 is APPLIED for Karthik on Job #3 (future deadline)
        Application withdrawn = applicationService.withdrawByStudent(karthik, 7L, "Accepted another path");
        assertThat(withdrawn.getApplicationStatus()).isEqualTo(ApplicationStatus.WITHDRAWN);

        Student shruti = studentRepository.findByRegisterNumberIgnoreCase("ME2026002").orElseThrow();
        // Application #13 is SELECTED
        assertThatThrownBy(() -> applicationService.withdrawByStudent(shruti, 13L, "Too late"))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void offerCreationRequiresSelectedAndEnforcesStudentOwnership() {
        User officer = userRepository.findByEmailIgnoreCase("officer@careerbridge.edu").orElseThrow();
        // App #7 is APPLIED (not SELECTED)
        assertThatThrownBy(() -> offerService.createOffer(7L, new BigDecimal("6.00"), LocalDate.now(), null, null, officer))
                .isInstanceOf(BusinessRuleException.class);

        // App #13 is SELECTED -> creating offer moves app to OFFERED
        Offer offer = offerService.createOffer(13L, new BigDecimal("7.25"), LocalDate.now(), LocalDate.now().plusMonths(6), LocalDate.now().plusDays(15), officer);
        assertThat(offer.getOfferStatus()).isEqualTo(OfferStatus.PENDING);
        assertThat(applicationRepository.findById(13L).orElseThrow().getApplicationStatus()).isEqualTo(ApplicationStatus.OFFERED);

        // Student 1 (Ananya) already holds TWO offers (#1 ACCEPTED, #2 PENDING)
        List<Offer> ananyaOffers = offerRepository.findByApplication_Student_StudentIdOrderByOfferDateDesc(1L, org.springframework.data.domain.PageRequest.of(0, 10)).getContent();
        assertThat(ananyaOffers).hasSize(2);

        // Cross-student offer access blocked
        Student rohan = studentRepository.findByRegisterNumberIgnoreCase("IT2026001").orElseThrow();
        assertThatThrownBy(() -> offerService.respondAsStudent(rohan, 2L, OfferStatus.ACCEPTED))
                .isInstanceOf(AccessForbiddenException.class);
    }
}
