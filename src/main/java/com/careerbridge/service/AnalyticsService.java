package com.careerbridge.service;

import com.careerbridge.entity.AcademicRecord;
import com.careerbridge.entity.JobPosting;
import com.careerbridge.entity.Student;
import com.careerbridge.repository.AcademicRecordRepository;
import com.careerbridge.repository.JobPostingRepository;
import com.careerbridge.repository.StudentRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;

/**
 * Analytics backed strictly by real MySQL native SQL queries, views,
 * and the stored procedure sp_generate_placement_statistics.
 */
@Service
public class AnalyticsService {

    @PersistenceContext
    private EntityManager entityManager;

    private final StudentRepository studentRepository;
    private final AcademicRecordRepository academicRecordRepository;
    private final JobPostingRepository jobPostingRepository;
    private final EligibilityService eligibilityService;

    public AnalyticsService(StudentRepository studentRepository,
                            AcademicRecordRepository academicRecordRepository,
                            JobPostingRepository jobPostingRepository,
                            EligibilityService eligibilityService) {
        this.studentRepository = studentRepository;
        this.academicRecordRepository = academicRecordRepository;
        this.jobPostingRepository = jobPostingRepository;
        this.eligibilityService = eligibilityService;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getSummaryMetrics(LocalDate fromDate, LocalDate toDate,
                                                 Long departmentId, Integer graduationYear, Long companyId, Long jobId) {
        Map<String, Object> metrics = new LinkedHashMap<>();

        StringBuilder studentWhere = new StringBuilder(" WHERE 1=1 ");
        if (departmentId != null) studentWhere.append(" AND s.department_id = :deptId ");
        if (graduationYear != null) studentWhere.append(" AND s.graduation_year = :gradYear ");

        Query sq = entityManager.createNativeQuery("SELECT COUNT(*) FROM students s " + studentWhere);
        if (departmentId != null) sq.setParameter("deptId", departmentId);
        if (graduationYear != null) sq.setParameter("gradYear", graduationYear);
        long totalStudents = ((Number) sq.getSingleResult()).longValue();

        StringBuilder appWhere = new StringBuilder(
                " FROM applications a "
                        + " JOIN students s ON a.student_id = s.student_id "
                        + " JOIN job_postings j ON a.job_id = j.job_id "
                        + " LEFT JOIN offers o ON o.application_id = a.application_id "
                        + " WHERE 1=1 ");
        if (fromDate != null) appWhere.append(" AND DATE(a.applied_at) >= :fromDate ");
        if (toDate != null) appWhere.append(" AND DATE(a.applied_at) <= :toDate ");
        if (departmentId != null) appWhere.append(" AND s.department_id = :deptId ");
        if (graduationYear != null) appWhere.append(" AND s.graduation_year = :gradYear ");
        if (companyId != null) appWhere.append(" AND j.company_id = :companyId ");
        if (jobId != null) appWhere.append(" AND j.job_id = :jobId ");

        String sql = "SELECT "
                + " COUNT(a.application_id) AS total_apps, "
                + " SUM(CASE WHEN a.application_status IN ('SHORTLISTED','IN_PROCESS','SELECTED','OFFERED') THEN 1 ELSE 0 END) AS shortlisted, "
                + " COUNT(DISTINCT CASE WHEN a.application_status IN ('SELECTED','OFFERED') THEN a.student_id END) AS placed_students, "
                + " COUNT(o.offer_id) AS total_offers, "
                + " COALESCE(MAX(o.offered_package), 0) AS highest_package, "
                + " COALESCE(AVG(o.offered_package), 0) AS average_package "
                + appWhere;

        Query aq = entityManager.createNativeQuery(sql);
        bindAppParams(aq, fromDate, toDate, departmentId, graduationYear, companyId, jobId);
        Object[] row = (Object[]) aq.getSingleResult();

        long eligibleCount = 0;
        if (jobId != null) {
            JobPosting job = jobPostingRepository.findById(jobId).orElse(null);
            if (job != null) {
                for (Student st : studentRepository.findAll()) {
                    if (departmentId != null && !st.getDepartment().getDepartmentId().equals(departmentId)) continue;
                    if (graduationYear != null && !st.getGraduationYear().equals(graduationYear)) continue;
                    AcademicRecord rec = academicRecordRepository.findByStudent_StudentId(st.getStudentId()).orElse(null);
                    if (eligibilityService.evaluate(st, rec, job).isEligible()) {
                        eligibleCount++;
                    }
                }
            }
        }

        metrics.put("totalStudents", totalStudents);
        metrics.put("eligibleStudents", eligibleCount);
        metrics.put("applications", toLong(row[0]));
        metrics.put("shortlisted", toLong(row[1]));
        metrics.put("placedStudents", toLong(row[2]));
        metrics.put("offers", toLong(row[3]));
        metrics.put("highestPackage", toBigDecimal(row[4]));
        metrics.put("averagePackage", toBigDecimal(row[5]));
        return metrics;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getDepartmentPlacementStats(Integer graduationYear) {
        if (graduationYear == null) {
            // Uses DB view vw_department_wise_placements directly
            String viewSql = "SELECT department_code, department_name, total_students, placed_students, placement_percentage "
                    + " FROM vw_department_wise_placements ORDER BY department_code";
            @SuppressWarnings("unchecked")
            List<Object[]> rows = entityManager.createNativeQuery(viewSql).getResultList();
            List<Map<String, Object>> out = new ArrayList<>();
            for (Object[] r : rows) {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("code", r[0]);
                item.put("name", r[1]);
                item.put("totalStudents", toLong(r[2]));
                item.put("placedStudents", toLong(r[3]));
                item.put("placementPercentage", toBigDecimal(r[4]).doubleValue());
                out.add(item);
            }
            return out;
        }

        String sql = "SELECT d.code, d.name, "
                + " COUNT(DISTINCT s.student_id) AS total_students, "
                + " COUNT(DISTINCT CASE WHEN a.application_status IN ('SELECTED','OFFERED') THEN s.student_id END) AS placed_students "
                + " FROM departments d "
                + " LEFT JOIN students s ON s.department_id = d.department_id AND s.graduation_year = :gradYear "
                + " LEFT JOIN applications a ON a.student_id = s.student_id "
                + " GROUP BY d.department_id, d.code, d.name "
                + " ORDER BY d.code";
        Query q = entityManager.createNativeQuery(sql);
        q.setParameter("gradYear", graduationYear);
        @SuppressWarnings("unchecked")
        List<Object[]> rows = q.getResultList();
        List<Map<String, Object>> out = new ArrayList<>();
        for (Object[] r : rows) {
            long total = toLong(r[2]);
            long placed = toLong(r[3]);
            double pct = total > 0 ? BigDecimal.valueOf(placed * 100.0 / total).setScale(1, RoundingMode.HALF_UP).doubleValue() : 0.0;
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("code", r[0]);
            item.put("name", r[1]);
            item.put("totalStudents", total);
            item.put("placedStudents", placed);
            item.put("placementPercentage", pct);
            out.add(item);
        }
        return out;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getOverallViewSummary() {
        // Uses DB view vw_placement_summary directly
        Object[] r = (Object[]) entityManager.createNativeQuery(
                "SELECT total_students, total_companies, active_drives, total_applications, shortlisted_count, "
                        + " placed_students, total_offers, accepted_offers, highest_package, average_package "
                        + " FROM vw_placement_summary").getSingleResult();
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("totalStudents", toLong(r[0]));
        map.put("totalCompanies", toLong(r[1]));
        map.put("activeDrives", toLong(r[2]));
        map.put("totalApplications", toLong(r[3]));
        map.put("shortlistedCount", toLong(r[4]));
        map.put("placedStudents", toLong(r[5]));
        map.put("totalOffers", toLong(r[6]));
        map.put("acceptedOffers", toLong(r[7]));
        map.put("highestPackage", toBigDecimal(r[8]));
        map.put("averagePackage", toBigDecimal(r[9]));
        return map;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getStudentApplicationSummaryView() {
        // Uses DB view vw_student_application_summary directly
        @SuppressWarnings("unchecked")
        List<Object[]> rows = entityManager.createNativeQuery(
                "SELECT register_number, full_name, department_code, graduation_year, cgpa, is_verified, "
                        + " total_applications, selected_apps, total_offers, best_offer_package "
                        + " FROM vw_student_application_summary "
                        + " ORDER BY best_offer_package DESC, total_applications DESC, register_number ASC LIMIT 15")
                .getResultList();
        List<Map<String, Object>> out = new ArrayList<>();
        for (Object[] r : rows) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("registerNumber", r[0]);
            row.put("fullName", r[1]);
            row.put("departmentCode", r[2]);
            row.put("graduationYear", r[3]);
            row.put("cgpa", r[4] != null ? toBigDecimal(r[4]) : null);
            row.put("verified", Boolean.TRUE.equals(r[5]) || (r[5] instanceof Number n && n.intValue() == 1));
            row.put("totalApplications", toLong(r[6]));
            row.put("selectedApps", toLong(r[7]));
            row.put("totalOffers", toLong(r[8]));
            row.put("bestOfferPackage", toBigDecimal(r[9]));
            out.add(row);
        }
        return out;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getCompanyWiseSelections() {
        // Uses DB view vw_company_wise_selections
        String sql = "SELECT company_name, total_applications, shortlisted_count, selected_count, offers_count, highest_package "
                + " FROM vw_company_wise_selections ORDER BY selected_count DESC, company_name ASC";
        @SuppressWarnings("unchecked")
        List<Object[]> rows = entityManager.createNativeQuery(sql).getResultList();
        List<Map<String, Object>> out = new ArrayList<>();
        for (Object[] r : rows) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("companyName", r[0]);
            item.put("applications", toLong(r[1]));
            item.put("shortlisted", toLong(r[2]));
            item.put("selected", toLong(r[3]));
            item.put("offers", toLong(r[4]));
            item.put("highestPackage", toBigDecimal(r[5]));
            out.add(item);
        }
        return out;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getJobWiseApplicationCounts(Long companyId) {
        String sql = "SELECT CONCAT(c.company_name, ' - ', j.job_title) AS label, COUNT(a.application_id) AS app_count "
                + " FROM job_postings j "
                + " JOIN companies c ON c.company_id = j.company_id "
                + " LEFT JOIN applications a ON a.job_id = j.job_id "
                + (companyId != null ? " WHERE j.company_id = :companyId " : "")
                + " GROUP BY j.job_id, c.company_name, j.job_title "
                + " ORDER BY app_count DESC, label ASC LIMIT 12";
        Query q = entityManager.createNativeQuery(sql);
        if (companyId != null) q.setParameter("companyId", companyId);
        @SuppressWarnings("unchecked")
        List<Object[]> rows = q.getResultList();
        List<Map<String, Object>> out = new ArrayList<>();
        for (Object[] r : rows) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("label", r[0]);
            item.put("count", toLong(r[1]));
            out.add(item);
        }
        return out;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getMostDemandedSkills() {
        String sql = "SELECT sk.skill_name, COUNT(jrs.job_id) AS demand_count "
                + " FROM job_required_skills jrs "
                + " JOIN skills sk ON sk.skill_id = jrs.skill_id "
                + " GROUP BY sk.skill_id, sk.skill_name "
                + " ORDER BY demand_count DESC, sk.skill_name ASC LIMIT 12";
        @SuppressWarnings("unchecked")
        List<Object[]> rows = entityManager.createNativeQuery(sql).getResultList();
        List<Map<String, Object>> out = new ArrayList<>();
        for (Object[] r : rows) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("skill", r[0]);
            item.put("count", toLong(r[1]));
            out.add(item);
        }
        return out;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getYearWiseComparison() {
        String sql = "SELECT s.graduation_year, "
                + " COUNT(DISTINCT s.student_id) AS total_students, "
                + " COUNT(DISTINCT CASE WHEN a.application_status IN ('SELECTED','OFFERED') THEN s.student_id END) AS placed_students, "
                + " COALESCE(AVG(o.offered_package), 0) AS avg_package "
                + " FROM students s "
                + " LEFT JOIN applications a ON a.student_id = s.student_id "
                + " LEFT JOIN offers o ON o.application_id = a.application_id "
                + " GROUP BY s.graduation_year "
                + " ORDER BY s.graduation_year ASC";
        @SuppressWarnings("unchecked")
        List<Object[]> rows = entityManager.createNativeQuery(sql).getResultList();
        List<Map<String, Object>> out = new ArrayList<>();
        for (Object[] r : rows) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("year", r[0]);
            item.put("totalStudents", toLong(r[1]));
            item.put("placedStudents", toLong(r[2]));
            item.put("avgPackage", toBigDecimal(r[3]));
            out.add(item);
        }
        return out;
    }

    /**
     * Calls the MySQL stored procedure sp_generate_placement_statistics(IN p_graduation_year INT)
     * and returns its result rows (department breakdown + overall summary).
     */
    @Transactional(readOnly = true)
    public List<Map<String, Object>> callPlacementStatisticsProcedure(int graduationYear) {
        Query q = entityManager.createNativeQuery("CALL sp_generate_placement_statistics(:gradYear)");
        q.setParameter("gradYear", graduationYear);
        @SuppressWarnings("unchecked")
        List<Object[]> rows = q.getResultList();
        List<Map<String, Object>> out = new ArrayList<>();
        for (Object[] r : rows) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("scope", r[0]);
            row.put("totalStudents", toLong(r[1]));
            row.put("totalApplications", toLong(r[2]));
            row.put("placedStudents", toLong(r[3]));
            row.put("placementPercentage", toBigDecimal(r[4]));
            row.put("avgPackage", toBigDecimal(r[5]));
            row.put("highestPackage", toBigDecimal(r[6]));
            out.add(row);
        }
        return out;
    }

    // CSV export queries
    @Transactional(readOnly = true)
    @SuppressWarnings("unchecked")
    public List<Object[]> getStudentsExportRows() {
        String sql = "SELECT s.register_number, u.full_name, u.email, d.code, s.graduation_year, "
                + " COALESCE(ar.cgpa, 0), COALESCE(ar.active_backlogs, 0), COALESCE(ar.is_verified, FALSE), u.account_status "
                + " FROM students s "
                + " JOIN users u ON u.user_id = s.user_id "
                + " JOIN departments d ON d.department_id = s.department_id "
                + " LEFT JOIN academic_records ar ON ar.student_id = s.student_id "
                + " ORDER BY s.register_number";
        return entityManager.createNativeQuery(sql).getResultList();
    }

    @Transactional(readOnly = true)
    @SuppressWarnings("unchecked")
    public List<Object[]> getApplicationsExportRows() {
        String sql = "SELECT a.application_id, s.register_number, u.full_name, d.code, c.company_name, j.job_title, "
                + " a.application_status, a.cgpa_at_apply, a.active_backlogs_at_apply, a.applied_at "
                + " FROM applications a "
                + " JOIN students s ON s.student_id = a.student_id "
                + " JOIN users u ON u.user_id = s.user_id "
                + " JOIN departments d ON d.department_id = s.department_id "
                + " JOIN job_postings j ON j.job_id = a.job_id "
                + " JOIN companies c ON c.company_id = j.company_id "
                + " ORDER BY a.applied_at DESC";
        return entityManager.createNativeQuery(sql).getResultList();
    }

    @Transactional(readOnly = true)
    @SuppressWarnings("unchecked")
    public List<Object[]> getPlacementsExportRows() {
        String sql = "SELECT s.register_number, u.full_name, d.code, s.graduation_year, c.company_name, j.job_title, "
                + " a.application_status, COALESCE(o.offered_package, 0), COALESCE(o.offer_status, 'NO_OFFER') "
                + " FROM applications a "
                + " JOIN students s ON s.student_id = a.student_id "
                + " JOIN users u ON u.user_id = s.user_id "
                + " JOIN departments d ON d.department_id = s.department_id "
                + " JOIN job_postings j ON j.job_id = a.job_id "
                + " JOIN companies c ON c.company_id = j.company_id "
                + " LEFT JOIN offers o ON o.application_id = a.application_id "
                + " WHERE a.application_status IN ('SELECTED','OFFERED') "
                + " ORDER BY d.code, s.register_number";
        return entityManager.createNativeQuery(sql).getResultList();
    }

    @Transactional(readOnly = true)
    @SuppressWarnings("unchecked")
    public List<Object[]> getOffersExportRows() {
        String sql = "SELECT o.offer_id, s.register_number, u.full_name, d.code, c.company_name, j.job_title, "
                + " o.offered_package, o.offer_date, o.joining_date, o.offer_expiry_date, o.offer_status "
                + " FROM offers o "
                + " JOIN applications a ON a.application_id = o.application_id "
                + " JOIN students s ON s.student_id = a.student_id "
                + " JOIN users u ON u.user_id = s.user_id "
                + " JOIN departments d ON d.department_id = s.department_id "
                + " JOIN job_postings j ON j.job_id = a.job_id "
                + " JOIN companies c ON c.company_id = j.company_id "
                + " ORDER BY o.offer_date DESC";
        return entityManager.createNativeQuery(sql).getResultList();
    }

    private void bindAppParams(Query q, LocalDate fromDate, LocalDate toDate,
                               Long departmentId, Integer graduationYear, Long companyId, Long jobId) {
        if (fromDate != null) q.setParameter("fromDate", fromDate);
        if (toDate != null) q.setParameter("toDate", toDate);
        if (departmentId != null) q.setParameter("deptId", departmentId);
        if (graduationYear != null) q.setParameter("gradYear", graduationYear);
        if (companyId != null) q.setParameter("companyId", companyId);
        if (jobId != null) q.setParameter("jobId", jobId);
    }

    private long toLong(Object val) {
        return val == null ? 0L : ((Number) val).longValue();
    }

    private BigDecimal toBigDecimal(Object val) {
        if (val == null) return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        return new BigDecimal(val.toString()).setScale(2, RoundingMode.HALF_UP);
    }
}
