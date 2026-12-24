package com.careerbridge.controller;

import com.careerbridge.entity.*;
import com.careerbridge.exception.BusinessRuleException;
import com.careerbridge.repository.ApplicationRepository;
import com.careerbridge.security.SecurityContextHelper;
import com.careerbridge.service.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.*;

@Controller
@RequestMapping("/student/drives")
public class StudentDriveController {

    private final JobPostingService jobPostingService;
    private final DepartmentService departmentService;
    private final StudentService studentService;
    private final EligibilityService eligibilityService;
    private final ApplicationService applicationService;
    private final ApplicationRepository applicationRepository;
    private final SecurityContextHelper securityContextHelper;

    public StudentDriveController(JobPostingService jobPostingService,
                                  DepartmentService departmentService,
                                  StudentService studentService,
                                  EligibilityService eligibilityService,
                                  ApplicationService applicationService,
                                  ApplicationRepository applicationRepository,
                                  SecurityContextHelper securityContextHelper) {
        this.jobPostingService = jobPostingService;
        this.departmentService = departmentService;
        this.studentService = studentService;
        this.eligibilityService = eligibilityService;
        this.applicationService = applicationService;
        this.applicationRepository = applicationRepository;
        this.securityContextHelper = securityContextHelper;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String q,
                       @RequestParam(required = false) Long departmentId,
                       @RequestParam(defaultValue = "false") boolean eligibleOnly,
                       @RequestParam(defaultValue = "0") int page,
                       Model model) {
        Student student = securityContextHelper.getCurrentStudent();
        AcademicRecord record = studentService.getAcademicRecord(student.getStudentId());

        int safePage = Math.max(page, 0);
        int pageSize = 10;
        Pageable pageable = PageRequest.of(safePage, pageSize, Sort.by("applicationDeadline").ascending());

        Map<Long, EligibilityResult> eligibilityMap = new HashMap<>();
        Set<Long> appliedJobIds = new HashSet<>();
        for (Application a : applicationRepository.findByStudent_StudentId(student.getStudentId())) {
            appliedJobIds.add(a.getJob().getJobId());
        }

        Page<JobPosting> jobsPage;
        List<JobPosting> displayedJobs;
        if (eligibleOnly) {
            // Evaluate all matching published drives BEFORE paginating so eligible items on later pages are never hidden
            List<JobPosting> allMatching = jobPostingService.searchJobs(
                    q, JobStatus.PUBLISHED, departmentId,
                    PageRequest.of(0, 1000, Sort.by("applicationDeadline").ascending())).getContent();
            List<JobPosting> eligibleAll = new ArrayList<>();
            for (JobPosting job : allMatching) {
                EligibilityResult result = eligibilityService.evaluate(student, record, job);
                eligibilityMap.put(job.getJobId(), result);
                if (result.isEligible()) {
                    eligibleAll.add(job);
                }
            }
            int from = Math.min(safePage * pageSize, eligibleAll.size());
            int to = Math.min(from + pageSize, eligibleAll.size());
            displayedJobs = eligibleAll.subList(from, to);
            jobsPage = new PageImpl<>(displayedJobs, pageable, eligibleAll.size());
        } else {
            jobsPage = jobPostingService.searchJobs(q, JobStatus.PUBLISHED, departmentId, pageable);
            displayedJobs = jobsPage.getContent();
            for (JobPosting job : displayedJobs) {
                eligibilityMap.put(job.getJobId(), eligibilityService.evaluate(student, record, job));
            }
        }

        StringBuilder baseUrl = new StringBuilder("/student/drives?");
        if (q != null && !q.isBlank()) baseUrl.append("q=").append(q.trim()).append("&");
        if (departmentId != null) baseUrl.append("departmentId=").append(departmentId).append("&");
        if (eligibleOnly) baseUrl.append("eligibleOnly=true&");

        model.addAttribute("jobsPage", jobsPage);
        model.addAttribute("jobs", displayedJobs);
        model.addAttribute("eligibilityMap", eligibilityMap);
        model.addAttribute("appliedJobIds", appliedJobIds);
        model.addAttribute("now", LocalDateTime.now());
        model.addAttribute("departments", departmentService.findAll());
        model.addAttribute("q", q);
        model.addAttribute("departmentId", departmentId);
        model.addAttribute("eligibleOnly", eligibleOnly);
        model.addAttribute("baseUrl", baseUrl.toString());
        model.addAttribute("record", record);
        model.addAttribute("activeNav", "drives");
        model.addAttribute("pageTitle", "Placement Drives");
        return "student/drives/list";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Student student = securityContextHelper.getCurrentStudent();
        JobPosting job = jobPostingService.findById(id);
        if (job.getStatus() != JobStatus.PUBLISHED) {
            throw new BusinessRuleException("This placement drive is not currently published.");
        }
        AcademicRecord record = studentService.getAcademicRecord(student.getStudentId());
        EligibilityResult eligibility = eligibilityService.evaluate(student, record, job);
        Application existingApp = applicationRepository
                .findByStudent_StudentIdAndJob_JobId(student.getStudentId(), id).orElse(null);

        model.addAttribute("job", job);
        model.addAttribute("eligibility", eligibility);
        model.addAttribute("existingApp", existingApp);
        model.addAttribute("resumes", studentService.getResumes(student.getStudentId()));
        model.addAttribute("deadlinePassed", job.getApplicationDeadline().isBefore(LocalDateTime.now()));
        model.addAttribute("activeNav", "drives");
        model.addAttribute("pageTitle", job.getCompany().getCompanyName() + " - " + job.getJobTitle());
        return "student/drives/detail";
    }

    @PostMapping("/{id}/apply")
    public String apply(@PathVariable Long id,
                        @RequestParam(required = false) Long resumeId,
                        RedirectAttributes redirectAttributes) {
        if (resumeId == null) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Please upload and select a resume before applying to this drive.");
            return "redirect:/student/drives/" + id;
        }
        Student student = securityContextHelper.getCurrentStudent();
        try {
            Application app = applicationService.submitApplication(student, id, resumeId);
            redirectAttributes.addFlashAttribute("successMessage", "Application submitted successfully!");
            return "redirect:/student/applications/" + app.getApplicationId();
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/student/drives/" + id;
        }
    }
}
