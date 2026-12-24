package com.careerbridge.controller;

import com.careerbridge.entity.Notification;
import com.careerbridge.entity.User;
import com.careerbridge.security.SecurityContextHelper;
import com.careerbridge.service.NotificationService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class NotificationController {

    private final NotificationService notificationService;
    private final SecurityContextHelper securityContextHelper;

    public NotificationController(NotificationService notificationService,
                                  SecurityContextHelper securityContextHelper) {
        this.notificationService = notificationService;
        this.securityContextHelper = securityContextHelper;
    }

    @GetMapping("/student/notifications")
    public String studentList(@RequestParam(defaultValue = "0") int page, Model model) {
        return renderNotifications("/student/notifications", page, model);
    }

    @PostMapping("/student/notifications/{id}/read")
    public String studentMarkRead(@PathVariable Long id) {
        User user = securityContextHelper.getCurrentUser();
        notificationService.markAsRead(id, user.getUserId());
        return "redirect:/student/notifications";
    }

    @PostMapping("/student/notifications/read-all")
    public String studentMarkAllRead(RedirectAttributes redirectAttributes) {
        User user = securityContextHelper.getCurrentUser();
        notificationService.markAllAsRead(user.getUserId());
        redirectAttributes.addFlashAttribute("successMessage", "All notifications marked as read.");
        return "redirect:/student/notifications";
    }

    @GetMapping("/officer/notifications")
    public String officerList(@RequestParam(defaultValue = "0") int page, Model model) {
        return renderNotifications("/officer/notifications", page, model);
    }

    @PostMapping("/officer/notifications/{id}/read")
    public String officerMarkRead(@PathVariable Long id) {
        User user = securityContextHelper.getCurrentUser();
        notificationService.markAsRead(id, user.getUserId());
        return "redirect:/officer/notifications";
    }

    @PostMapping("/officer/notifications/read-all")
    public String officerMarkAllRead(RedirectAttributes redirectAttributes) {
        User user = securityContextHelper.getCurrentUser();
        notificationService.markAllAsRead(user.getUserId());
        redirectAttributes.addFlashAttribute("successMessage", "All notifications marked as read.");
        return "redirect:/officer/notifications";
    }

    private String renderNotifications(String baseUrl, int page, Model model) {
        User user = securityContextHelper.getCurrentUser();
        Page<Notification> notifications = notificationService.getUserNotifications(
                user.getUserId(), PageRequest.of(Math.max(page, 0), 15));
        model.addAttribute("notifications", notifications);
        model.addAttribute("baseUrl", baseUrl);
        model.addAttribute("activeNav", "notifications");
        model.addAttribute("pageTitle", "Notifications");
        return "notifications/list";
    }
}
