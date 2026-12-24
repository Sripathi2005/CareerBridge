package com.careerbridge.controller;

import com.careerbridge.entity.ApplicationStatus;
import com.careerbridge.entity.JobStatus;
import com.careerbridge.repository.*;
import com.careerbridge.service.AnalyticsService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/officer")
public class OfficerDashboardController {

    private final StudentRepository studentRepository;
    private final CompanyRepository companyRepository;
    private final JobPostingRepository jobPostingRepository;
    private final ApplicationRepository applicationRepository;
    private final OfferRepository offerRepository;
    private final ApplicationStatusHistoryRepository historyRepository;
    private final AnalyticsService analyticsService;

    public OfficerDashboardController(StudentRepository studentRepository,
                                      CompanyRepository companyRepository,
                                      JobPostingRepository jobPostingRepository,
                                      ApplicationRepository applicationRepository,
                                      OfferRepository offerRepository,
                                      ApplicationStatusHistoryRepository historyRepository,
                                      AnalyticsService analyticsService) {
        this.studentRepository = studentRepository;
        this.companyRepository = companyRepository;
        this.jobPostingRepository = jobPostingRepository;
        this.applicationRepository = applicationRepository;
        this.offerRepository = offerRepository;
        this.historyRepository = historyRepository;
        this.analyticsService = analyticsService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        java.util.Map<String, Object> overall = analyticsService.getOverallViewSummary();
        model.addAttribute("totalStudents", overall.get("totalStudents"));
        model.addAttribute("totalCompanies", overall.get("totalCompanies"));
        model.addAttribute("activeDrives", overall.get("activeDrives"));
        model.addAttribute("totalApplications", overall.get("totalApplications"));
        model.addAttribute("shortlistedCount", overall.get("shortlistedCount"));
        model.addAttribute("selectedCount", overall.get("placedStudents"));
        model.addAttribute("totalOffers", overall.get("totalOffers"));
        model.addAttribute("departmentStats", analyticsService.getDepartmentPlacementStats(null));
        model.addAttribute("companySelections", analyticsService.getCompanyWiseSelections());
        model.addAttribute("recentActivity", historyRepository.findTop10ByOrderByChangedAtDescHistoryIdDesc());
        model.addAttribute("activeNav", "dashboard");
        model.addAttribute("pageTitle", "Officer Dashboard");
        return "officer/dashboard";
    }
}
