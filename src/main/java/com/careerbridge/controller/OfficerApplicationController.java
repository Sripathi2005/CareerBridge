package com.careerbridge.controller;

import com.careerbridge.entity.Application;
import com.careerbridge.entity.ApplicationStatus;
import com.careerbridge.entity.User;
import com.careerbridge.exception.BusinessRuleException;
import com.careerbridge.repository.JobPostingRepository;
import com.careerbridge.security.SecurityContextHelper;
import com.careerbridge.service.ApplicationService;
import com.careerbridge.service.ApplicationStatusTransitionValidator;
import com.careerbridge.service.CompanyService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/officer/applications")
public class OfficerApplicationController {

    private final ApplicationService applicationService;
    private final CompanyService companyService;
    private final JobPostingRepository jobPostingRepository;
    private final SecurityContextHelper securityContextHelper;

    public OfficerApplicationController(ApplicationService applicationService,
                                        CompanyService companyService,
                                        JobPostingRepository jobPostingRepository,
                                        SecurityContextHelper securityContextHelper) {
        this.applicationService = applicationService;
        this.companyService = companyService;
        this.jobPostingRepository = jobPostingRepository;
        this.securityContextHelper = securityContextHelper;
    }

    @GetMapping
    public String list(@RequestParam(required = false) Long companyId,
                       @RequestParam(required = false) Long jobId,
                       @RequestParam(required = false) ApplicationStatus status,
                       @RequestParam(defaultValue = "0") int page,
                       Model model) {
        Page<Application> applications = applicationService.getOfficerApplications(
                companyId, jobId, status,
                PageRequest.of(Math.max(page, 0), 12, Sort.by("appliedAt").descending()));

        StringBuilder baseUrl = new StringBuilder("/officer/applications?");
        if (companyId != null) baseUrl.append("companyId=").append(companyId).append("&");
        if (jobId != null) baseUrl.append("jobId=").append(jobId).append("&");
        if (status != null) baseUrl.append("status=").append(status).append("&");

        model.addAttribute("applications", applications);
        model.addAttribute("companies", companyService.findAll());
        model.addAttribute("jobs", jobPostingRepository.findAll(Sort.by("jobTitle")));
        model.addAttribute("statuses", ApplicationStatus.values());
        model.addAttribute("companyId", companyId);
        model.addAttribute("jobId", jobId);
        model.addAttribute("status", status);
        model.addAttribute("baseUrl", baseUrl.toString());
        model.addAttribute("activeNav", "applications");
        model.addAttribute("pageTitle", "Application Management");
        return "officer/applications/list";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Application app = applicationService.findById(id);
        model.addAttribute("app", app);
        model.addAttribute("history", applicationService.getHistory(id));
        model.addAttribute("allowedNextStatuses",
                ApplicationStatusTransitionValidator.allowedNext(app.getApplicationStatus()));
        model.addAttribute("activeNav", "applications");
        model.addAttribute("pageTitle", "Application #" + id);
        return "officer/applications/detail";
    }

    @PostMapping("/{id}/status")
    public String changeStatus(@PathVariable Long id,
                               @RequestParam ApplicationStatus newStatus,
                               @RequestParam(required = false) String remarks,
                               RedirectAttributes redirectAttributes) {
        try {
            User officer = securityContextHelper.getCurrentUser();
            applicationService.changeStatus(id, newStatus, officer, remarks);
            redirectAttributes.addFlashAttribute("successMessage", "Application status updated to " + newStatus + ".");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/officer/applications/" + id;
    }
}
