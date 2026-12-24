package com.careerbridge.controller;

import com.careerbridge.entity.Announcement;
import com.careerbridge.entity.AnnouncementScope;
import com.careerbridge.entity.User;
import com.careerbridge.exception.BusinessRuleException;
import com.careerbridge.security.SecurityContextHelper;
import com.careerbridge.service.AnnouncementService;
import com.careerbridge.service.DepartmentService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/officer/announcements")
public class OfficerAnnouncementController {

    private final AnnouncementService announcementService;
    private final DepartmentService departmentService;
    private final SecurityContextHelper securityContextHelper;

    public OfficerAnnouncementController(AnnouncementService announcementService,
                                         DepartmentService departmentService,
                                         SecurityContextHelper securityContextHelper) {
        this.announcementService = announcementService;
        this.departmentService = departmentService;
        this.securityContextHelper = securityContextHelper;
    }

    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page, Model model) {
        Page<Announcement> announcements = announcementService.listAll(PageRequest.of(Math.max(page, 0), 10));
        model.addAttribute("announcements", announcements);
        model.addAttribute("departments", departmentService.findAll());
        model.addAttribute("scopes", AnnouncementScope.values());
        model.addAttribute("baseUrl", "/officer/announcements");
        model.addAttribute("activeNav", "announcements");
        model.addAttribute("pageTitle", "Announcements");
        return "officer/announcements/list";
    }

    @PostMapping
    public String create(@RequestParam String title,
                         @RequestParam String message,
                         @RequestParam AnnouncementScope targetScope,
                         @RequestParam(required = false) List<Long> departmentIds,
                         @RequestParam(required = false) String graduationYears,
                         RedirectAttributes redirectAttributes) {
        try {
            User officer = securityContextHelper.getCurrentUser();
            announcementService.createAndBroadcast(title, message, targetScope, departmentIds, graduationYears, officer);
            redirectAttributes.addFlashAttribute("successMessage", "Announcement published and notifications sent.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/officer/announcements";
    }
}
