package com.careerbridge.controller;

import com.careerbridge.dto.OfficerStudentFormDto;
import com.careerbridge.entity.AccountStatus;
import com.careerbridge.entity.Student;
import com.careerbridge.entity.User;
import com.careerbridge.exception.BusinessRuleException;
import com.careerbridge.security.SecurityContextHelper;
import com.careerbridge.service.DepartmentService;
import com.careerbridge.service.StudentService;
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
@RequestMapping("/officer/students")
public class OfficerStudentController {

    private final StudentService studentService;
    private final DepartmentService departmentService;
    private final SecurityContextHelper securityContextHelper;

    public OfficerStudentController(StudentService studentService,
                                    DepartmentService departmentService,
                                    SecurityContextHelper securityContextHelper) {
        this.studentService = studentService;
        this.departmentService = departmentService;
        this.securityContextHelper = securityContextHelper;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String q,
                       @RequestParam(required = false) Long departmentId,
                       @RequestParam(required = false) Integer graduationYear,
                       @RequestParam(defaultValue = "0") int page,
                       Model model) {
        Page<Student> students = studentService.searchStudents(
                q, departmentId, graduationYear,
                PageRequest.of(Math.max(page, 0), 10, Sort.by("registerNumber").ascending()));

        StringBuilder baseUrl = new StringBuilder("/officer/students?");
        if (q != null && !q.isBlank()) baseUrl.append("q=").append(q.trim()).append("&");
        if (departmentId != null) baseUrl.append("departmentId=").append(departmentId).append("&");
        if (graduationYear != null) baseUrl.append("graduationYear=").append(graduationYear).append("&");

        model.addAttribute("students", students);
        model.addAttribute("departments", departmentService.findAll());
        model.addAttribute("q", q);
        model.addAttribute("departmentId", departmentId);
        model.addAttribute("graduationYear", graduationYear);
        model.addAttribute("baseUrl", baseUrl.toString());
        model.addAttribute("activeNav", "students");
        model.addAttribute("pageTitle", "Student Management");
        return "officer/students/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("form", new OfficerStudentFormDto());
        model.addAttribute("departments", departmentService.findAll());
        model.addAttribute("statuses", AccountStatus.values());
        model.addAttribute("activeNav", "students");
        model.addAttribute("pageTitle", "Add Student");
        return "officer/students/form";
    }

    @PostMapping("/new")
    public String create(@Valid @ModelAttribute("form") OfficerStudentFormDto form,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("departments", departmentService.findAll());
            model.addAttribute("statuses", AccountStatus.values());
            model.addAttribute("activeNav", "students");
            model.addAttribute("pageTitle", "Add Student");
            return "officer/students/form";
        }
        try {
            Student saved = studentService.createStudentByOfficer(form);
            redirectAttributes.addFlashAttribute("successMessage", "Student added successfully.");
            return "redirect:/officer/students/" + saved.getStudentId();
        } catch (BusinessRuleException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("departments", departmentService.findAll());
            model.addAttribute("statuses", AccountStatus.values());
            model.addAttribute("activeNav", "students");
            model.addAttribute("pageTitle", "Add Student");
            return "officer/students/form";
        }
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Student student = studentService.findById(id);
        model.addAttribute("student", student);
        model.addAttribute("record", studentService.getAcademicRecord(id));
        model.addAttribute("auditLogs", studentService.getAcademicAuditHistory(id));
        model.addAttribute("skills", studentService.getStudentSkills(id));
        model.addAttribute("certifications", studentService.getCertifications(id));
        model.addAttribute("resumes", studentService.getResumes(id));
        model.addAttribute("activeNav", "students");
        model.addAttribute("pageTitle", "Student Details");
        return "officer/students/detail";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Student s = studentService.findById(id);
        OfficerStudentFormDto dto = new OfficerStudentFormDto();
        dto.setStudentId(s.getStudentId());
        dto.setFullName(s.getUser().getFullName());
        dto.setEmail(s.getUser().getEmail());
        dto.setRegisterNumber(s.getRegisterNumber());
        dto.setDepartmentId(s.getDepartment().getDepartmentId());
        dto.setPhone(s.getPhone());
        dto.setDateOfBirth(s.getDateOfBirth());
        dto.setGraduationYear(s.getGraduationYear());
        dto.setAddress(s.getAddress());
        dto.setAccountStatus(s.getUser().getAccountStatus());

        model.addAttribute("form", dto);
        model.addAttribute("departments", departmentService.findAll());
        model.addAttribute("statuses", AccountStatus.values());
        model.addAttribute("activeNav", "students");
        model.addAttribute("pageTitle", "Edit Student");
        return "officer/students/form";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("form") OfficerStudentFormDto form,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        form.setStudentId(id);
        if (bindingResult.hasErrors()) {
            model.addAttribute("departments", departmentService.findAll());
            model.addAttribute("statuses", AccountStatus.values());
            model.addAttribute("activeNav", "students");
            model.addAttribute("pageTitle", "Edit Student");
            return "officer/students/form";
        }
        try {
            studentService.updateStudentByOfficer(id, form);
            redirectAttributes.addFlashAttribute("successMessage", "Student updated successfully.");
            return "redirect:/officer/students/" + id;
        } catch (BusinessRuleException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("departments", departmentService.findAll());
            model.addAttribute("statuses", AccountStatus.values());
            model.addAttribute("activeNav", "students");
            model.addAttribute("pageTitle", "Edit Student");
            return "officer/students/form";
        }
    }

    @PostMapping("/{id}/status")
    public String toggleStatus(@PathVariable Long id,
                               @RequestParam AccountStatus status,
                               RedirectAttributes redirectAttributes) {
        studentService.setStudentAccountStatus(id, status);
        redirectAttributes.addFlashAttribute("successMessage", "Student account status updated to " + status + ".");
        return "redirect:/officer/students/" + id;
    }

    @PostMapping("/{id}/verify-academics")
    public String verifyAcademics(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            User officer = securityContextHelper.getCurrentUser();
            studentService.verifyAcademicRecord(id, officer);
            redirectAttributes.addFlashAttribute("successMessage", "Academic record verified.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/officer/students/" + id;
    }

    @PostMapping("/{id}/revoke-verification")
    public String revokeVerification(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            studentService.revokeAcademicVerification(id);
            redirectAttributes.addFlashAttribute("warningMessage", "Academic record verification revoked.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/officer/students/" + id;
    }
}
