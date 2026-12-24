package com.careerbridge.controller;

import com.careerbridge.repository.JobPostingRepository;
import com.careerbridge.service.AnalyticsService;
import com.careerbridge.service.CompanyService;
import com.careerbridge.service.DepartmentService;
import com.careerbridge.util.CsvExporter;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/officer/analytics")
public class OfficerAnalyticsController {

    private final AnalyticsService analyticsService;
    private final DepartmentService departmentService;
    private final CompanyService companyService;
    private final JobPostingRepository jobPostingRepository;

    public OfficerAnalyticsController(AnalyticsService analyticsService,
                                      DepartmentService departmentService,
                                      CompanyService companyService,
                                      JobPostingRepository jobPostingRepository) {
        this.analyticsService = analyticsService;
        this.departmentService = departmentService;
        this.companyService = companyService;
        this.jobPostingRepository = jobPostingRepository;
    }

    @GetMapping
    public String analyticsPage(@RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate fromDate,
                                @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate toDate,
                                @RequestParam(required = false) Long departmentId,
                                @RequestParam(required = false) Integer graduationYear,
                                @RequestParam(required = false) Long companyId,
                                @RequestParam(required = false) Long jobId,
                                @RequestParam(defaultValue = "2026") int procYear,
                                Model model) {
        model.addAttribute("summary", analyticsService.getSummaryMetrics(fromDate, toDate, departmentId, graduationYear, companyId, jobId));
        model.addAttribute("overallView", analyticsService.getOverallViewSummary());
        model.addAttribute("studentSummaries", analyticsService.getStudentApplicationSummaryView());
        model.addAttribute("procStats", analyticsService.callPlacementStatisticsProcedure(procYear));
        model.addAttribute("departments", departmentService.findAll());
        model.addAttribute("companies", companyService.findAll());
        model.addAttribute("jobs", jobPostingRepository.findAll(Sort.by("jobTitle")));
        model.addAttribute("fromDate", fromDate);
        model.addAttribute("toDate", toDate);
        model.addAttribute("departmentId", departmentId);
        model.addAttribute("graduationYear", graduationYear);
        model.addAttribute("companyId", companyId);
        model.addAttribute("jobId", jobId);
        model.addAttribute("procYear", procYear);
        model.addAttribute("activeNav", "analytics");
        model.addAttribute("pageTitle", "Reports & Analytics");
        return "officer/analytics/index";
    }

    // --- JSON endpoints strictly for Chart.js ---

    @GetMapping("/api/summary")
    @ResponseBody
    public Map<String, Object> apiSummary(@RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate fromDate,
                                          @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate toDate,
                                          @RequestParam(required = false) Long departmentId,
                                          @RequestParam(required = false) Integer graduationYear,
                                          @RequestParam(required = false) Long companyId,
                                          @RequestParam(required = false) Long jobId) {
        return analyticsService.getSummaryMetrics(fromDate, toDate, departmentId, graduationYear, companyId, jobId);
    }

    @GetMapping("/api/department-placements")
    @ResponseBody
    public List<Map<String, Object>> apiDepartmentPlacements(@RequestParam(required = false) Integer graduationYear) {
        return analyticsService.getDepartmentPlacementStats(graduationYear);
    }

    @GetMapping("/api/company-selections")
    @ResponseBody
    public List<Map<String, Object>> apiCompanySelections() {
        return analyticsService.getCompanyWiseSelections();
    }

    @GetMapping("/api/job-applications")
    @ResponseBody
    public List<Map<String, Object>> apiJobApplications(@RequestParam(required = false) Long companyId) {
        return analyticsService.getJobWiseApplicationCounts(companyId);
    }

    @GetMapping("/api/demanded-skills")
    @ResponseBody
    public List<Map<String, Object>> apiDemandedSkills() {
        return analyticsService.getMostDemandedSkills();
    }

    @GetMapping("/api/year-comparison")
    @ResponseBody
    public List<Map<String, Object>> apiYearComparison() {
        return analyticsService.getYearWiseComparison();
    }

    // --- CSV exports ---

    @GetMapping("/export/students")
    public ResponseEntity<byte[]> exportStudents() {
        String[] headers = {"Register Number", "Full Name", "Email", "Department", "Graduation Year", "CGPA", "Active Backlogs", "Verified", "Account Status"};
        return csvResponse("careerbridge-students.csv", CsvExporter.toCsv(headers, analyticsService.getStudentsExportRows()));
    }

    @GetMapping("/export/applications")
    public ResponseEntity<byte[]> exportApplications() {
        String[] headers = {"Application ID", "Register Number", "Student Name", "Department", "Company", "Job Title", "Status", "CGPA at Apply", "Active Backlogs at Apply", "Applied At"};
        return csvResponse("careerbridge-applications.csv", CsvExporter.toCsv(headers, analyticsService.getApplicationsExportRows()));
    }

    @GetMapping("/export/placements")
    public ResponseEntity<byte[]> exportPlacements() {
        String[] headers = {"Register Number", "Student Name", "Department", "Graduation Year", "Company", "Job Title", "Application Status", "Offered Package (LPA)", "Offer Status"};
        return csvResponse("careerbridge-placements.csv", CsvExporter.toCsv(headers, analyticsService.getPlacementsExportRows()));
    }

    @GetMapping("/export/offers")
    public ResponseEntity<byte[]> exportOffers() {
        String[] headers = {"Offer ID", "Register Number", "Student Name", "Department", "Company", "Job Title", "Offered Package (LPA)", "Offer Date", "Joining Date", "Expiry Date", "Offer Status"};
        return csvResponse("careerbridge-offers.csv", CsvExporter.toCsv(headers, analyticsService.getOffersExportRows()));
    }

    private ResponseEntity<byte[]> csvResponse(String filename, String content) {
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(filename, StandardCharsets.UTF_8)
                .build();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(content.getBytes(StandardCharsets.UTF_8));
    }
}
