package com.careerbridge.controller;

import com.careerbridge.entity.*;
import com.careerbridge.exception.BusinessRuleException;
import com.careerbridge.repository.ApplicationRepository;
import com.careerbridge.security.SecurityContextHelper;
import com.careerbridge.service.OfferService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/officer/offers")
public class OfficerOfferController {

    private final OfferService offerService;
    private final ApplicationRepository applicationRepository;
    private final SecurityContextHelper securityContextHelper;

    public OfficerOfferController(OfferService offerService,
                                  ApplicationRepository applicationRepository,
                                  SecurityContextHelper securityContextHelper) {
        this.offerService = offerService;
        this.applicationRepository = applicationRepository;
        this.securityContextHelper = securityContextHelper;
    }

    @GetMapping
    public String list(@RequestParam(required = false) OfferStatus status,
                       @RequestParam(defaultValue = "0") int page,
                       Model model) {
        Page<Offer> offers = offerService.getAllOffers(status, PageRequest.of(Math.max(page, 0), 12));
        model.addAttribute("offers", offers);
        model.addAttribute("statuses", OfferStatus.values());
        model.addAttribute("status", status);
        model.addAttribute("baseUrl", status != null ? "/officer/offers?status=" + status : "/officer/offers");
        model.addAttribute("activeNav", "offers");
        model.addAttribute("pageTitle", "Offer Management");
        return "officer/offers/list";
    }

    @GetMapping("/new")
    public String newForm(@RequestParam(required = false) Long applicationId, Model model) {
        List<Application> selectedApps = applicationRepository.findAll(Sort.by("appliedAt").descending()).stream()
                .filter(a -> a.getApplicationStatus() == ApplicationStatus.SELECTED)
                .toList();
        model.addAttribute("selectedApps", selectedApps);
        model.addAttribute("selectedApplicationId", applicationId);
        model.addAttribute("today", LocalDate.now());
        model.addAttribute("activeNav", "offers");
        model.addAttribute("pageTitle", "Release Offer");
        return "officer/offers/form";
    }

    @PostMapping("/new")
    public String create(@RequestParam Long applicationId,
                         @RequestParam BigDecimal offeredPackage,
                         @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate offerDate,
                         @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate joiningDate,
                         @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate offerExpiryDate,
                         RedirectAttributes redirectAttributes) {
        try {
            User officer = securityContextHelper.getCurrentUser();
            offerService.createOffer(applicationId, offeredPackage, offerDate, joiningDate, offerExpiryDate, officer);
            redirectAttributes.addFlashAttribute("successMessage", "Offer released and student notified.");
            return "redirect:/officer/offers";
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/officer/offers/new?applicationId=" + applicationId;
        }
    }

    @PostMapping("/{id}/update")
    public String update(@PathVariable Long id,
                         @RequestParam BigDecimal offeredPackage,
                         @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate joiningDate,
                         @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate offerExpiryDate,
                         @RequestParam OfferStatus offerStatus,
                         RedirectAttributes redirectAttributes) {
        try {
            offerService.updateOffer(id, offeredPackage, joiningDate, offerExpiryDate, offerStatus);
            redirectAttributes.addFlashAttribute("successMessage", "Offer updated.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/officer/offers";
    }
}
