package com.careerbridge.controller;

import com.careerbridge.dto.JobPostingDto;
import com.careerbridge.entity.*;
import com.careerbridge.exception.BusinessRuleException;
import com.careerbridge.repository.AcademicRecordRepository;
import com.careerbridge.repository.ApplicationRepository;
import com.careerbridge.repository.SkillRepository;
import com.careerbridge.repository.StudentRepository;
import com.careerbridge.security.SecurityContextHelper;
import com.careerbridge.service.*;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/officer/jobs")
public class OfficerJobController {

    private final JobPostingService jobPostingService;
    private final CompanyService companyService;
    private final DepartmentService departmentService;
    private final SkillRepository skillRepository;
    private final ApplicationRepository applicationRepository;
    private final StudentRepository studentRepository;
    private final AcademicRecordRepository academicRecordRepository;
    private final EligibilityService eligibilityService;
    private final SecurityContextHelper securityContextHelper;

    public OfficerJobController(JobPostingService jobPostingService,
                                CompanyService companyService,
                                DepartmentService departmentService,
                                SkillRepository skillRepository,
                                ApplicationRepository applicationRepository,
                                StudentRepository studentRepository,
                                AcademicRecordRepository academicRecordRepository,
                                EligibilityService eligibilityService,
                                SecurityContextHelper securityContextHelper) {
        this.jobPostingService = jobPostingService;
        this.companyService = companyService;
        this.departmentService = departmentService;
        this.skillRepository = skillRepository;
        this.applicationRepository = applicationRepository;
        this.studentRepository = studentRepository;
        this.academicRecordRepository = academicRecordRepository;
        this.eligibilityService = eligibilityService;
        this.securityContextHelper = securityContextHelper;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String q,
                       @RequestParam(required = false) JobStatus status,
                       @RequestParam(defaultValue = "0") int page,
                       Model model) {
        Page<JobPosting> jobs = jobPostingService.searchJobs(
                q, status, null,
                PageRequest.of(Math.max(page, 0), 10, Sort.by("createdAt").descending()));
        StringBuilder baseUrl = new StringBuilder("/officer/jobs?");
        if (q != null && !q.isBlank()) baseUrl.append("q=").append(q.trim()).append("&");
        if (status != null) baseUrl.append("status=").append(status).append("&");

        model.addAttribute("jobs", jobs);
        model.addAttribute("statuses", JobStatus.values());
        model.addAttribute("q", q);
        model.addAttribute("status", status);
        model.addAttribute("baseUrl", baseUrl.toString());
        model.addAttribute("activeNav", "jobs");
        model.addAttribute("pageTitle", "Job Drive Management");
        return "officer/jobs/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("form", new JobPostingDto());
        model.addAttribute("hasApplications", false);
        populateFormLookups(model);
        model.addAttribute("pageTitle", "Create Job Drive");
        return "officer/jobs/form";
    }

    @PostMapping("/new")
    public String create(@Valid @ModelAttribute("form") JobPostingDto form,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("hasApplications", false);
            populateFormLookups(model);
            model.addAttribute("pageTitle", "Create Job Drive");
            return "officer/jobs/form";
        }
        try {
            User officer = securityContextHelper.getCurrentUser();
            JobPosting saved = jobPostingService.createDraft(form, officer);
            redirectAttributes.addFlashAttribute("successMessage", "Job drive saved as DRAFT.");
            return "redirect:/officer/jobs/" + saved.getJobId();
        } catch (BusinessRuleException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("hasApplications", false);
            populateFormLookups(model);
            model.addAttribute("pageTitle", "Create Job Drive");
            return "officer/jobs/form";
        }
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        JobPosting job = jobPostingService.findById(id);
        List<Application> applications = applicationRepository.findByJob_JobIdOrderByAppliedAtDesc(id);

        model.addAttribute("job", job);
        model.addAttribute("applications", applications);
        model.addAttribute("activeNav", "jobs");
        model.addAttribute("pageTitle", job.getJobTitle());
        return "officer/jobs/detail";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        JobPosting job = jobPostingService.findById(id);
        model.addAttribute("form", jobPostingService.toDto(job));
        model.addAttribute("hasApplications", jobPostingService.hasApplications(id));
        populateFormLookups(model);
        model.addAttribute("pageTitle", "Edit Job Drive");
        return "officer/jobs/form";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("form") JobPostingDto form,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        form.setJobId(id);
        if (bindingResult.hasErrors()) {
            model.addAttribute("hasApplications", jobPostingService.hasApplications(id));
            populateFormLookups(model);
            model.addAttribute("pageTitle", "Edit Job Drive");
            return "officer/jobs/form";
        }
        try {
            jobPostingService.update(id, form);
            redirectAttributes.addFlashAttribute("successMessage", "Job drive updated successfully.");
            return "redirect:/officer/jobs/" + id;
        } catch (BusinessRuleException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("hasApplications", jobPostingService.hasApplications(id));
            populateFormLookups(model);
            model.addAttribute("pageTitle", "Edit Job Drive");
            return "officer/jobs/form";
        }
    }

    @PostMapping("/{id}/publish")
    public String publish(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            jobPostingService.publish(id);
            redirectAttributes.addFlashAttribute("successMessage", "Job drive published and eligible students notified.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/officer/jobs/" + id;
    }

    @PostMapping("/{id}/close")
    public String close(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            jobPostingService.close(id);
            redirectAttributes.addFlashAttribute("successMessage", "Job drive closed.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/officer/jobs/" + id;
    }

    @PostMapping("/{id}/cancel")
    public String cancel(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            jobPostingService.cancel(id);
            redirectAttributes.addFlashAttribute("warningMessage", "Job drive cancelled.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/officer/jobs/" + id;
    }

    @GetMapping("/{id}/eligibility")
    public String eligibilityList(@PathVariable Long id, Model model) {
        JobPosting job = jobPostingService.findById(id);
        List<Student> students = studentRepository.findAll(Sort.by("registerNumber"));
        List<StudentEligibilityRow> eligible = new ArrayList<>();
        List<StudentEligibilityRow> ineligible = new ArrayList<>();

        for (Student student : students) {
            AcademicRecord record = academicRecordRepository.findByStudent_StudentId(student.getStudentId()).orElse(null);
            EligibilityResult result = eligibilityService.evaluate(student, record, job);
            StudentEligibilityRow row = new StudentEligibilityRow(student, record, result);
            if (result.isEligible()) {
                eligible.add(row);
            } else {
                ineligible.add(row);
            }
        }

        model.addAttribute("job", job);
        model.addAttribute("eligibleRows", eligible);
        model.addAttribute("ineligibleRows", ineligible);
        model.addAttribute("activeNav", "jobs");
        model.addAttribute("pageTitle", "Eligibility Report");
        return "officer/jobs/eligibility";
    }

    private void populateFormLookups(Model model) {
        model.addAttribute("companies", companyService.findAll());
        model.addAttribute("departments", departmentService.findAll());
        model.addAttribute("skills", skillRepository.findAll(Sort.by("skillName")));
        model.addAttribute("employmentTypes", EmploymentType.values());
        model.addAttribute("activeNav", "jobs");
    }

    public record StudentEligibilityRow(Student student, AcademicRecord record, EligibilityResult result) {
    }
}
