package com.careerbridge.controller;

import com.careerbridge.entity.RoleName;
import com.careerbridge.security.CustomUserDetails;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home(Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()
                && authentication.getPrincipal() instanceof CustomUserDetails user) {
            if (user.getRoleName() == RoleName.PLACEMENT_OFFICER) {
                return "redirect:/officer/dashboard";
            }
            if (user.getRoleName() == RoleName.STUDENT) {
                return "redirect:/student/dashboard";
            }
        }
        return "redirect:/auth/login";
    }
}
