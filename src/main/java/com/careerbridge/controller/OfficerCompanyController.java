package com.careerbridge.controller;

import com.careerbridge.dto.CompanyDto;
import com.careerbridge.entity.Company;
import com.careerbridge.exception.BusinessRuleException;
import com.careerbridge.service.CompanyService;
import com.careerbridge.service.JobPostingService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/officer/companies")
public class OfficerCompanyController {

    private final CompanyService companyService;
    private final JobPostingService jobPostingService;

    public OfficerCompanyController(CompanyService companyService, JobPostingService jobPostingService) {
        this.companyService = companyService;
        this.jobPostingService = jobPostingService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String q,
                       @RequestParam(defaultValue = "0") int page,
                       Model model) {
        Page<Company> companies = companyService.search(q, PageRequest.of(Math.max(page, 0), 10, Sort.by("companyName")));
        model.addAttribute("companies", companies);
        model.addAttribute("q", q);
        model.addAttribute("baseUrl", q != null && !q.isBlank() ? "/officer/companies?q=" + q.trim() : "/officer/companies");
        model.addAttribute("activeNav", "companies");
        model.addAttribute("pageTitle", "Company Management");
        return "officer/companies/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("form", new CompanyDto());
        model.addAttribute("activeNav", "companies");
        model.addAttribute("pageTitle", "Add Company");
        return "officer/companies/form";
    }

    @PostMapping("/new")
    public String create(@Valid @ModelAttribute("form") CompanyDto form,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("activeNav", "companies");
            model.addAttribute("pageTitle", "Add Company");
            return "officer/companies/form";
        }
        try {
            Company saved = companyService.create(form);
            redirectAttributes.addFlashAttribute("successMessage", "Company added successfully.");
            return "redirect:/officer/companies/" + saved.getCompanyId();
        } catch (BusinessRuleException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("activeNav", "companies");
            model.addAttribute("pageTitle", "Add Company");
            return "officer/companies/form";
        }
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Company company = companyService.findById(id);
        model.addAttribute("company", company);
        model.addAttribute("jobs", jobPostingService.findByCompany(id));
        model.addAttribute("activeNav", "companies");
        model.addAttribute("pageTitle", company.getCompanyName());
        return "officer/companies/detail";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Company c = companyService.findById(id);
        CompanyDto dto = new CompanyDto();
        dto.setCompanyId(c.getCompanyId());
        dto.setCompanyName(c.getCompanyName());
        dto.setIndustry(c.getIndustry());
        dto.setWebsite(c.getWebsite());
        dto.setLocation(c.getLocation());
        dto.setDescription(c.getDescription());
        dto.setContactPerson(c.getContactPerson());
        dto.setContactEmail(c.getContactEmail());
        model.addAttribute("form", dto);
        model.addAttribute("activeNav", "companies");
        model.addAttribute("pageTitle", "Edit Company");
        return "officer/companies/form";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("form") CompanyDto form,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        form.setCompanyId(id);
        if (bindingResult.hasErrors()) {
            model.addAttribute("activeNav", "companies");
            model.addAttribute("pageTitle", "Edit Company");
            return "officer/companies/form";
        }
        try {
            companyService.update(id, form);
            redirectAttributes.addFlashAttribute("successMessage", "Company updated successfully.");
            return "redirect:/officer/companies/" + id;
        } catch (BusinessRuleException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("activeNav", "companies");
            model.addAttribute("pageTitle", "Edit Company");
            return "officer/companies/form";
        }
    }
}
