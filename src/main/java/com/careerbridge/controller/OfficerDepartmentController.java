package com.careerbridge.controller;

import com.careerbridge.dto.DepartmentDto;
import com.careerbridge.entity.Department;
import com.careerbridge.exception.BusinessRuleException;
import com.careerbridge.service.DepartmentService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/officer/departments")
public class OfficerDepartmentController {

    private final DepartmentService departmentService;

    public OfficerDepartmentController(DepartmentService departmentService) {
        this.departmentService = departmentService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("departments", departmentService.findAll());
        model.addAttribute("studentCounts", departmentService.getStudentCountsByDepartment());
        model.addAttribute("form", new DepartmentDto());
        model.addAttribute("activeNav", "departments");
        model.addAttribute("pageTitle", "Department Management");
        return "officer/departments/list";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") DepartmentDto form,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("departments", departmentService.findAll());
            model.addAttribute("studentCounts", departmentService.getStudentCountsByDepartment());
            model.addAttribute("activeNav", "departments");
            model.addAttribute("pageTitle", "Department Management");
            return "officer/departments/list";
        }
        try {
            departmentService.create(form);
            redirectAttributes.addFlashAttribute("successMessage", "Department added successfully.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/officer/departments";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Department dept = departmentService.findById(id);
        DepartmentDto dto = new DepartmentDto();
        dto.setDepartmentId(dept.getDepartmentId());
        dto.setCode(dept.getCode());
        dto.setName(dept.getName());
        model.addAttribute("form", dto);
        model.addAttribute("activeNav", "departments");
        model.addAttribute("pageTitle", "Edit Department");
        return "officer/departments/edit";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("form") DepartmentDto form,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            form.setDepartmentId(id);
            model.addAttribute("activeNav", "departments");
            model.addAttribute("pageTitle", "Edit Department");
            return "officer/departments/edit";
        }
        try {
            departmentService.update(id, form);
            redirectAttributes.addFlashAttribute("successMessage", "Department updated successfully.");
            return "redirect:/officer/departments";
        } catch (BusinessRuleException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("activeNav", "departments");
            model.addAttribute("pageTitle", "Edit Department");
            return "officer/departments/edit";
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            departmentService.delete(id);
            redirectAttributes.addFlashAttribute("successMessage", "Department deleted.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/officer/departments";
    }
}
