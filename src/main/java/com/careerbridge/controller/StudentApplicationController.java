package com.careerbridge.controller;

import com.careerbridge.entity.Application;
import com.careerbridge.entity.ApplicationStatus;
import com.careerbridge.entity.Student;
import com.careerbridge.exception.BusinessRuleException;
import com.careerbridge.repository.InterviewScheduleRepository;
import com.careerbridge.repository.OfferRepository;
import com.careerbridge.security.SecurityContextHelper;
import com.careerbridge.service.ApplicationService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;

@Controller
@RequestMapping("/student/applications")
public class StudentApplicationController {

    private final ApplicationService applicationService;
    private final InterviewScheduleRepository interviewScheduleRepository;
    private final OfferRepository offerRepository;
    private final SecurityContextHelper securityContextHelper;

    public StudentApplicationController(ApplicationService applicationService,
                                        InterviewScheduleRepository interviewScheduleRepository,
                                        OfferRepository offerRepository,
                                        SecurityContextHelper securityContextHelper) {
        this.applicationService = applicationService;
        this.interviewScheduleRepository = interviewScheduleRepository;
        this.offerRepository = offerRepository;
        this.securityContextHelper = securityContextHelper;
    }

    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page, Model model) {
        Student student = securityContextHelper.getCurrentStudent();
        Page<Application> applications = applicationService.getStudentApplications(
                student.getStudentId(), PageRequest.of(Math.max(page, 0), 10));
        model.addAttribute("applications", applications);
        model.addAttribute("baseUrl", "/student/applications");
        model.addAttribute("activeNav", "applications");
        model.addAttribute("pageTitle", "My Applications");
        return "student/applications/list";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Student student = securityContextHelper.getCurrentStudent();
        Application app = applicationService.getApplicationForStudent(id, student.getStudentId());
        boolean canWithdraw = (app.getApplicationStatus() == ApplicationStatus.APPLIED
                || app.getApplicationStatus() == ApplicationStatus.SHORTLISTED)
                && app.getJob().getApplicationDeadline().isAfter(LocalDateTime.now());

        model.addAttribute("app", app);
        model.addAttribute("history", applicationService.getHistory(id));
        model.addAttribute("interviews", interviewScheduleRepository.findByApplication_ApplicationIdOrderByRound_RoundNumberAsc(id));
        model.addAttribute("offer", offerRepository.findByApplication_ApplicationId(id).orElse(null));
        model.addAttribute("canWithdraw", canWithdraw);
        model.addAttribute("activeNav", "applications");
        model.addAttribute("pageTitle", "Application Details");
        return "student/applications/detail";
    }

    @PostMapping("/{id}/withdraw")
    public String withdraw(@PathVariable Long id,
                           @RequestParam(required = false) String remarks,
                           RedirectAttributes redirectAttributes) {
        Student student = securityContextHelper.getCurrentStudent();
        try {
            applicationService.withdrawByStudent(student, id, remarks);
            redirectAttributes.addFlashAttribute("warningMessage", "Application withdrawn.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/student/applications/" + id;
    }
}
