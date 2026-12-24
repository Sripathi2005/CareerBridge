package com.careerbridge.controller;

import com.careerbridge.entity.*;
import com.careerbridge.exception.BusinessRuleException;
import com.careerbridge.repository.ApplicationRepository;
import com.careerbridge.repository.JobPostingRepository;
import com.careerbridge.security.SecurityContextHelper;
import com.careerbridge.service.InterviewService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequestMapping("/officer/interviews")
public class OfficerInterviewController {

    private final InterviewService interviewService;
    private final JobPostingRepository jobPostingRepository;
    private final ApplicationRepository applicationRepository;
    private final SecurityContextHelper securityContextHelper;

    public OfficerInterviewController(InterviewService interviewService,
                                      JobPostingRepository jobPostingRepository,
                                      ApplicationRepository applicationRepository,
                                      SecurityContextHelper securityContextHelper) {
        this.interviewService = interviewService;
        this.jobPostingRepository = jobPostingRepository;
        this.applicationRepository = applicationRepository;
        this.securityContextHelper = securityContextHelper;
    }

    @GetMapping
    public String list(@RequestParam(required = false) Long applicationId,
                       @RequestParam(defaultValue = "0") int page,
                       Model model) {
        Page<InterviewSchedule> schedules = interviewService.getAllSchedules(PageRequest.of(Math.max(page, 0), 12));
        List<Application> schedulableApps = applicationRepository.findAll(Sort.by("appliedAt").descending()).stream()
                .filter(a -> a.getApplicationStatus() == ApplicationStatus.SHORTLISTED
                        || a.getApplicationStatus() == ApplicationStatus.IN_PROCESS)
                .toList();

        Application selectedApp = applicationId != null ? applicationRepository.findById(applicationId).orElse(null) : null;
        List<InterviewRound> roundsForSelected = selectedApp != null
                ? interviewService.getRoundsForJob(selectedApp.getJob().getJobId()) : List.of();

        model.addAttribute("schedules", schedules);
        model.addAttribute("schedulableApps", schedulableApps);
        model.addAttribute("selectedApp", selectedApp);
        model.addAttribute("roundsForSelected", roundsForSelected);
        model.addAttribute("modes", InterviewMode.values());
        model.addAttribute("outcomes", InterviewOutcome.values());
        model.addAttribute("scheduleStatuses", ScheduleStatus.values());
        model.addAttribute("baseUrl", "/officer/interviews");
        model.addAttribute("activeNav", "interviews");
        model.addAttribute("pageTitle", "Interview Management");
        return "officer/interviews/list";
    }

    @GetMapping("/rounds")
    public String manageRounds(@RequestParam(required = false) Long jobId, Model model) {
        List<JobPosting> jobs = jobPostingRepository.findAll(Sort.by("createdAt").descending());
        Long selectedJobId = jobId != null ? jobId : (jobs.isEmpty() ? null : jobs.get(0).getJobId());
        List<InterviewRound> rounds = selectedJobId != null ? interviewService.getRoundsForJob(selectedJobId) : List.of();

        model.addAttribute("jobs", jobs);
        model.addAttribute("selectedJobId", selectedJobId);
        model.addAttribute("rounds", rounds);
        model.addAttribute("activeNav", "interviews");
        model.addAttribute("pageTitle", "Interview Rounds");
        return "officer/interviews/rounds";
    }

    @PostMapping("/rounds")
    public String addRound(@RequestParam Long jobId,
                           @RequestParam Integer roundNumber,
                           @RequestParam String roundName,
                           @RequestParam(required = false) String description,
                           RedirectAttributes redirectAttributes) {
        try {
            interviewService.createRound(jobId, roundNumber, roundName, description);
            redirectAttributes.addFlashAttribute("successMessage", "Interview round added.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/officer/interviews/rounds?jobId=" + jobId;
    }

    @PostMapping("/rounds/{roundId}/delete")
    public String deleteRound(@PathVariable Long roundId,
                              @RequestParam Long jobId,
                              RedirectAttributes redirectAttributes) {
        try {
            interviewService.deleteRound(roundId);
            redirectAttributes.addFlashAttribute("successMessage", "Interview round deleted.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/officer/interviews/rounds?jobId=" + jobId;
    }

    @PostMapping("/schedule")
    public String schedule(@RequestParam Long applicationId,
                           @RequestParam Long roundId,
                           @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm") LocalDateTime scheduledAt,
                           @RequestParam InterviewMode interviewMode,
                           @RequestParam String locationOrLink,
                           RedirectAttributes redirectAttributes) {
        try {
            User officer = securityContextHelper.getCurrentUser();
            interviewService.scheduleInterview(applicationId, roundId, scheduledAt, interviewMode, locationOrLink, officer);
            redirectAttributes.addFlashAttribute("successMessage", "Interview scheduled and student notified.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/officer/interviews";
    }

    @PostMapping("/{scheduleId}/reschedule")
    public String reschedule(@PathVariable Long scheduleId,
                             @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm") LocalDateTime scheduledAt,
                             @RequestParam InterviewMode interviewMode,
                             @RequestParam String locationOrLink,
                             @RequestParam ScheduleStatus scheduleStatus,
                             RedirectAttributes redirectAttributes) {
        try {
            interviewService.reschedule(scheduleId, scheduledAt, interviewMode, locationOrLink, scheduleStatus);
            redirectAttributes.addFlashAttribute("successMessage", "Interview schedule updated.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/officer/interviews";
    }

    @PostMapping("/{scheduleId}/result")
    public String recordResult(@PathVariable Long scheduleId,
                               @RequestParam InterviewOutcome result,
                               @RequestParam(required = false) String feedback,
                               @RequestParam(defaultValue = "false") boolean publish,
                               RedirectAttributes redirectAttributes) {
        try {
            interviewService.recordResult(scheduleId, result, feedback, publish);
            redirectAttributes.addFlashAttribute("successMessage",
                    publish ? "Result saved and published to student." : "Result saved (unpublished draft).");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/officer/interviews";
    }
}
