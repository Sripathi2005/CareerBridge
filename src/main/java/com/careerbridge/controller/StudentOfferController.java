package com.careerbridge.controller;

import com.careerbridge.entity.Offer;
import com.careerbridge.entity.OfferStatus;
import com.careerbridge.entity.Student;
import com.careerbridge.exception.BusinessRuleException;
import com.careerbridge.security.SecurityContextHelper;
import com.careerbridge.service.OfferService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/student/offers")
public class StudentOfferController {

    private final OfferService offerService;
    private final SecurityContextHelper securityContextHelper;

    public StudentOfferController(OfferService offerService,
                                  SecurityContextHelper securityContextHelper) {
        this.offerService = offerService;
        this.securityContextHelper = securityContextHelper;
    }

    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page, Model model) {
        Student student = securityContextHelper.getCurrentStudent();
        Page<Offer> offers = offerService.getStudentOffers(student.getStudentId(), PageRequest.of(Math.max(page, 0), 10));
        model.addAttribute("offers", offers);
        model.addAttribute("baseUrl", "/student/offers");
        model.addAttribute("activeNav", "offers");
        model.addAttribute("pageTitle", "My Offers");
        return "student/offers/list";
    }

    @PostMapping("/{id}/respond")
    public String respond(@PathVariable Long id,
                          @RequestParam OfferStatus decision,
                          RedirectAttributes redirectAttributes) {
        Student student = securityContextHelper.getCurrentStudent();
        try {
            offerService.respondAsStudent(student, id, decision);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Offer " + decision.name().toLowerCase() + " successfully.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/student/offers";
    }
}
