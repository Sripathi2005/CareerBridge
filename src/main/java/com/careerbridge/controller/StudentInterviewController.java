package com.careerbridge.controller;

import com.careerbridge.entity.InterviewSchedule;
import com.careerbridge.entity.Student;
import com.careerbridge.security.SecurityContextHelper;
import com.careerbridge.service.InterviewService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/student/interviews")
public class StudentInterviewController {

    private final InterviewService interviewService;
    private final SecurityContextHelper securityContextHelper;

    public StudentInterviewController(InterviewService interviewService,
                                      SecurityContextHelper securityContextHelper) {
        this.interviewService = interviewService;
        this.securityContextHelper = securityContextHelper;
    }

    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page, Model model) {
        Student student = securityContextHelper.getCurrentStudent();
        Page<InterviewSchedule> schedules = interviewService.getStudentSchedules(
                student.getStudentId(), PageRequest.of(Math.max(page, 0), 10));
        model.addAttribute("schedules", schedules);
        model.addAttribute("baseUrl", "/student/interviews");
        model.addAttribute("activeNav", "interviews");
        model.addAttribute("pageTitle", "Interview Schedule");
        return "student/interviews/list";
    }
}
