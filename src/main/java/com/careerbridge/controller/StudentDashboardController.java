package com.careerbridge.controller;

import com.careerbridge.entity.*;
import com.careerbridge.repository.ApplicationRepository;
import com.careerbridge.repository.JobPostingRepository;
import com.careerbridge.security.SecurityContextHelper;
import com.careerbridge.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/student")
public class StudentDashboardController {

    private final SecurityContextHelper securityContextHelper;
    private final StudentService studentService;
    private final JobPostingRepository jobPostingRepository;
    private final ApplicationRepository applicationRepository;
    private final EligibilityService eligibilityService;
    private final InterviewService interviewService;
    private final AnnouncementService announcementService;
    private final NotificationService notificationService;

    public StudentDashboardController(SecurityContextHelper securityContextHelper,
                                      StudentService studentService,
                                      JobPostingRepository jobPostingRepository,
                                      ApplicationRepository applicationRepository,
                                      EligibilityService eligibilityService,
                                      InterviewService interviewService,
                                      AnnouncementService announcementService,
                                      NotificationService notificationService) {
        this.securityContextHelper = securityContextHelper;
        this.studentService = studentService;
        this.jobPostingRepository = jobPostingRepository;
        this.applicationRepository = applicationRepository;
        this.eligibilityService = eligibilityService;
        this.interviewService = interviewService;
        this.announcementService = announcementService;
        this.notificationService = notificationService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        Student student = securityContextHelper.getCurrentStudent();
        AcademicRecord record = studentService.getAcademicRecord(student.getStudentId());

        LocalDateTime now = LocalDateTime.now();
        List<JobPosting> openDrives = jobPostingRepository.findByStatus(JobStatus.PUBLISHED).stream()
                .filter(job -> job.getApplicationDeadline() != null && job.getApplicationDeadline().isAfter(now))
                .toList();
        long eligibleCount = openDrives.stream()
                .filter(job -> eligibilityService.evaluate(student, record, job).isEligible())
                .count();

        List<Application> myApps = applicationRepository.findByStudent_StudentId(student.getStudentId());
        Map<ApplicationStatus, Long> statusSummary = new EnumMap<>(ApplicationStatus.class);
        for (ApplicationStatus st : ApplicationStatus.values()) {
            long cnt = myApps.stream().filter(a -> a.getApplicationStatus() == st).count();
            if (cnt > 0) {
                statusSummary.put(st, cnt);
            }
        }

        model.addAttribute("student", student);
        model.addAttribute("record", record);
        model.addAttribute("completionPct", studentService.calculateProfileCompletion(student));
        model.addAttribute("openDrivesCount", openDrives.size());
        model.addAttribute("eligibleDrivesCount", eligibleCount);
        model.addAttribute("applicationsCount", myApps.size());
        model.addAttribute("upcomingInterviews", interviewService.getUpcomingForStudent(student.getStudentId()));
        model.addAttribute("statusSummary", statusSummary);
        model.addAttribute("recentAnnouncements", announcementService.getRecentForStudent(student));
        model.addAttribute("recentNotifications", notificationService.getRecentNotifications(student.getUser().getUserId()));
        model.addAttribute("activeNav", "dashboard");
        model.addAttribute("pageTitle", "Student Dashboard");
        return "student/dashboard";
    }
}
