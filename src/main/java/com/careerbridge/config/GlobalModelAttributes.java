package com.careerbridge.config;

import com.careerbridge.repository.NotificationRepository;
import com.careerbridge.security.CustomUserDetails;
import com.careerbridge.security.SecurityContextHelper;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.Optional;

@ControllerAdvice(basePackages = "com.careerbridge.controller")
public class GlobalModelAttributes {

    private final SecurityContextHelper securityContextHelper;
    private final NotificationRepository notificationRepository;

    public GlobalModelAttributes(SecurityContextHelper securityContextHelper,
                                 NotificationRepository notificationRepository) {
        this.securityContextHelper = securityContextHelper;
        this.notificationRepository = notificationRepository;
    }

    @ModelAttribute
    public void populateCommonAttributes(Model model) {
        Optional<CustomUserDetails> current = securityContextHelper.getCurrentUserDetails();
        if (current.isPresent()) {
            CustomUserDetails user = current.get();
            model.addAttribute("currentUserName", user.getFullName());
            model.addAttribute("unreadNotificationCount",
                    notificationRepository.countByUser_UserIdAndIsReadFalse(user.getUserId()));
        } else {
            model.addAttribute("unreadNotificationCount", 0L);
        }
    }
}
