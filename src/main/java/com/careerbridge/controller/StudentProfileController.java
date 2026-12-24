package com.careerbridge.controller;

import com.careerbridge.dto.*;
import com.careerbridge.entity.*;
import com.careerbridge.exception.BusinessRuleException;
import com.careerbridge.repository.SkillRepository;
import com.careerbridge.security.SecurityContextHelper;
import com.careerbridge.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/student")
public class StudentProfileController {

    private final StudentService studentService;
    private final SkillRepository skillRepository;
    private final SecurityContextHelper securityContextHelper;

    public StudentProfileController(StudentService studentService,
                                    SkillRepository skillRepository,
                                    SecurityContextHelper securityContextHelper) {
        this.studentService = studentService;
        this.skillRepository = skillRepository;
        this.securityContextHelper = securityContextHelper;
    }

    @GetMapping("/profile")
    public String profilePage(Model model) {
        Student student = securityContextHelper.getCurrentStudent();
        StudentProfileDto dto = new StudentProfileDto();
        dto.setFullName(student.getUser().getFullName());
        dto.setPhone(student.getPhone());
        dto.setDateOfBirth(student.getDateOfBirth());
        dto.setAddress(student.getAddress());

        model.addAttribute("student", student);
        model.addAttribute("form", dto);
        model.addAttribute("completionPct", studentService.calculateProfileCompletion(student));
        model.addAttribute("activeNav", "profile");
        model.addAttribute("pageTitle", "My Profile");
        return "student/profile";
    }

    @PostMapping("/profile")
    public String updateProfile(@Valid @ModelAttribute("form") StudentProfileDto form,
                                BindingResult bindingResult,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        Student student = securityContextHelper.getCurrentStudent();
        if (bindingResult.hasErrors()) {
            model.addAttribute("student", student);
            model.addAttribute("completionPct", studentService.calculateProfileCompletion(student));
            model.addAttribute("activeNav", "profile");
            model.addAttribute("pageTitle", "My Profile");
            return "student/profile";
        }
        studentService.updatePersonalProfile(student, form);
        redirectAttributes.addFlashAttribute("successMessage", "Profile updated successfully.");
        return "redirect:/student/profile";
    }

    @GetMapping("/academics")
    public String academicsPage(Model model) {
        Student student = securityContextHelper.getCurrentStudent();
        AcademicRecord existing = studentService.getAcademicRecord(student.getStudentId());
        AcademicRecordDto dto = new AcademicRecordDto();
        if (existing != null) {
            dto.setCgpa(existing.getCgpa());
            dto.setActiveBacklogs(existing.getActiveBacklogs());
            dto.setHistoryBacklogs(existing.getHistoryBacklogs());
            dto.setTenthPercentage(existing.getTenthPercentage());
            dto.setTwelfthPercentage(existing.getTwelfthPercentage());
        }
        model.addAttribute("student", student);
        model.addAttribute("record", existing);
        model.addAttribute("form", dto);
        model.addAttribute("auditLogs", studentService.getAcademicAuditHistory(student.getStudentId()));
        model.addAttribute("activeNav", "academics");
        model.addAttribute("pageTitle", "Academic Details");
        return "student/academics";
    }

    @PostMapping("/academics")
    public String saveAcademics(@Valid @ModelAttribute("form") AcademicRecordDto form,
                                BindingResult bindingResult,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        Student student = securityContextHelper.getCurrentStudent();
        if (bindingResult.hasErrors()) {
            model.addAttribute("student", student);
            model.addAttribute("record", studentService.getAcademicRecord(student.getStudentId()));
            model.addAttribute("auditLogs", studentService.getAcademicAuditHistory(student.getStudentId()));
            model.addAttribute("activeNav", "academics");
            model.addAttribute("pageTitle", "Academic Details");
            return "student/academics";
        }
        studentService.saveAcademicRecordByStudent(student, form);
        redirectAttributes.addFlashAttribute("warningMessage",
                "Academic details saved. Verification has been reset and is pending review by the Placement Officer.");
        return "redirect:/student/academics";
    }

    @GetMapping("/skills")
    public String skillsPage(Model model) {
        Student student = securityContextHelper.getCurrentStudent();
        model.addAttribute("studentSkills", studentService.getStudentSkills(student.getStudentId()));
        model.addAttribute("certifications", studentService.getCertifications(student.getStudentId()));
        model.addAttribute("allSkills", skillRepository.findAll(Sort.by("skillName")));
        model.addAttribute("proficiencies", ProficiencyLevel.values());
        model.addAttribute("skillForm", new StudentSkillDto());
        model.addAttribute("certForm", new CertificationDto());
        model.addAttribute("activeNav", "skills");
        model.addAttribute("pageTitle", "Skills & Certifications");
        return "student/skills";
    }

    @PostMapping("/skills/add")
    public String addSkill(@Valid @ModelAttribute("skillForm") StudentSkillDto form,
                           BindingResult bindingResult,
                           RedirectAttributes redirectAttributes) {
        Student student = securityContextHelper.getCurrentStudent();
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please select a valid skill and proficiency level.");
            return "redirect:/student/skills";
        }
        try {
            studentService.addStudentSkill(student, form);
            redirectAttributes.addFlashAttribute("successMessage", "Skill saved successfully.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/student/skills";
    }

    @PostMapping("/skills/{skillId}/delete")
    public String deleteSkill(@PathVariable Long skillId, RedirectAttributes redirectAttributes) {
        Student student = securityContextHelper.getCurrentStudent();
        studentService.removeStudentSkill(student, skillId);
        redirectAttributes.addFlashAttribute("successMessage", "Skill removed.");
        return "redirect:/student/skills";
    }

    @PostMapping("/certifications/add")
    public String addCertification(@Valid @ModelAttribute("certForm") CertificationDto form,
                                   BindingResult bindingResult,
                                   RedirectAttributes redirectAttributes) {
        Student student = securityContextHelper.getCurrentStudent();
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please fill all required certification fields validly.");
            return "redirect:/student/skills";
        }
        studentService.addCertification(student, form);
        redirectAttributes.addFlashAttribute("successMessage", "Certification added.");
        return "redirect:/student/skills";
    }

    @PostMapping("/certifications/{certId}/delete")
    public String deleteCertification(@PathVariable Long certId, RedirectAttributes redirectAttributes) {
        Student student = securityContextHelper.getCurrentStudent();
        studentService.deleteCertification(student, certId);
        redirectAttributes.addFlashAttribute("successMessage", "Certification deleted.");
        return "redirect:/student/skills";
    }

    @GetMapping("/resumes")
    public String resumesPage(Model model) {
        Student student = securityContextHelper.getCurrentStudent();
        model.addAttribute("resumes", studentService.getResumes(student.getStudentId()));
        model.addAttribute("activeNav", "resumes");
        model.addAttribute("pageTitle", "Resume Management");
        return "student/resumes";
    }

    @PostMapping("/resumes/upload")
    public String uploadResume(@RequestParam("file") MultipartFile file,
                               @RequestParam(value = "makePrimary", defaultValue = "false") boolean makePrimary,
                               RedirectAttributes redirectAttributes) {
        Student student = securityContextHelper.getCurrentStudent();
        try {
            studentService.uploadResume(student, file, makePrimary);
            redirectAttributes.addFlashAttribute("successMessage", "Resume uploaded successfully.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/student/resumes";
    }

    @PostMapping("/resumes/{resumeId}/primary")
    public String setPrimaryResume(@PathVariable Long resumeId, RedirectAttributes redirectAttributes) {
        Student student = securityContextHelper.getCurrentStudent();
        studentService.setPrimaryResume(student, resumeId);
        redirectAttributes.addFlashAttribute("successMessage", "Primary resume updated.");
        return "redirect:/student/resumes";
    }

    @PostMapping("/resumes/{resumeId}/delete")
    public String deleteResume(@PathVariable Long resumeId, RedirectAttributes redirectAttributes) {
        Student student = securityContextHelper.getCurrentStudent();
        try {
            studentService.deleteResume(student, resumeId);
            redirectAttributes.addFlashAttribute("successMessage", "Resume deleted.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/student/resumes";
    }
}
