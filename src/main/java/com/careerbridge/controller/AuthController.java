package com.careerbridge.controller;

import com.careerbridge.dto.StudentRegistrationDto;
import com.careerbridge.exception.BusinessRuleException;
import com.careerbridge.repository.DepartmentRepository;
import com.careerbridge.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
    private final DepartmentRepository departmentRepository;

    public AuthController(AuthService authService, DepartmentRepository departmentRepository) {
        this.authService = authService;
        this.departmentRepository = departmentRepository;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("form", new StudentRegistrationDto());
        model.addAttribute("departments", departmentRepository.findAll(Sort.by("code")));
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("form") StudentRegistrationDto form,
                           BindingResult bindingResult,
                           Model model,
                           RedirectAttributes redirectAttributes) {
        if (form.getPassword() != null && form.getConfirmPassword() != null
                && !form.getPassword().equals(form.getConfirmPassword())) {
            bindingResult.rejectValue("confirmPassword", "password.mismatch", "Passwords do not match");
        }
        if (bindingResult.hasErrors()) {
            model.addAttribute("departments", departmentRepository.findAll(Sort.by("code")));
            return "auth/register";
        }
        try {
            authService.registerStudent(form);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Registration successful! You can now sign in with your email and password.");
            return "redirect:/auth/login";
        } catch (BusinessRuleException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("departments", departmentRepository.findAll(Sort.by("code")));
            return "auth/register";
        }
    }

    @GetMapping("/access-denied")
    public String accessDenied() {
        return "auth/access-denied";
    }

    @GetMapping("/inactive")
    public String inactiveAccount() {
        return "auth/inactive";
    }
}
