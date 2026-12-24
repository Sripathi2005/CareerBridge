-- =============================================================================
-- CareerBridge - SQL Views
-- Run order: schema.sql -> views.sql -> procedures.sql -> triggers.sql -> sample_data.sql
-- =============================================================================

CREATE OR REPLACE VIEW vw_placement_summary AS
SELECT
    (SELECT COUNT(*) FROM students) AS total_students,
    (SELECT COUNT(*) FROM companies) AS total_companies,
    (SELECT COUNT(*) FROM job_postings WHERE status = 'PUBLISHED') AS active_drives,
    (SELECT COUNT(*) FROM applications) AS total_applications,
    (SELECT COUNT(*) FROM applications
        WHERE application_status IN ('SHORTLISTED', 'IN_PROCESS', 'SELECTED', 'OFFERED')) AS shortlisted_count,
    (SELECT COUNT(DISTINCT student_id) FROM applications
        WHERE application_status IN ('SELECTED', 'OFFERED')) AS placed_students,
    (SELECT COUNT(*) FROM offers) AS total_offers,
    (SELECT COUNT(*) FROM offers WHERE offer_status = 'ACCEPTED') AS accepted_offers,
    (SELECT COALESCE(MAX(offered_package), 0.00) FROM offers) AS highest_package,
    (SELECT COALESCE(ROUND(AVG(offered_package), 2), 0.00) FROM offers) AS average_package;

CREATE OR REPLACE VIEW vw_company_wise_selections AS
SELECT
    c.company_id,
    c.company_name,
    c.industry,
    COUNT(DISTINCT j.job_id) AS total_jobs,
    COUNT(DISTINCT a.application_id) AS total_applications,
    COUNT(DISTINCT CASE
        WHEN a.application_status IN ('SHORTLISTED', 'IN_PROCESS', 'SELECTED', 'OFFERED')
        THEN a.application_id END) AS shortlisted_count,
    COUNT(DISTINCT CASE
        WHEN a.application_status IN ('SELECTED', 'OFFERED')
        THEN a.application_id END) AS selected_count,
    COUNT(DISTINCT o.offer_id) AS offers_count,
    COALESCE(MAX(o.offered_package), 0.00) AS highest_package,
    COALESCE(ROUND(AVG(o.offered_package), 2), 0.00) AS average_package
FROM companies c
LEFT JOIN job_postings j ON j.company_id = c.company_id
LEFT JOIN applications a ON a.job_id = j.job_id
LEFT JOIN offers o ON o.application_id = a.application_id
GROUP BY c.company_id, c.company_name, c.industry;

CREATE OR REPLACE VIEW vw_department_wise_placements AS
SELECT
    d.department_id,
    d.code AS department_code,
    d.name AS department_name,
    COUNT(DISTINCT s.student_id) AS total_students,
    COUNT(DISTINCT CASE WHEN ar.is_verified = TRUE THEN s.student_id END) AS verified_students,
    COUNT(DISTINCT CASE
        WHEN a.application_status IN ('SELECTED', 'OFFERED')
        THEN s.student_id END) AS placed_students,
    CASE
        WHEN COUNT(DISTINCT s.student_id) = 0 THEN 0.00
        ELSE ROUND(
            COUNT(DISTINCT CASE WHEN a.application_status IN ('SELECTED', 'OFFERED') THEN s.student_id END)
            * 100.0 / COUNT(DISTINCT s.student_id), 2)
    END AS placement_percentage,
    COALESCE(MAX(o.offered_package), 0.00) AS highest_package,
    COALESCE(ROUND(AVG(o.offered_package), 2), 0.00) AS average_package
FROM departments d
LEFT JOIN students s ON s.department_id = d.department_id
LEFT JOIN academic_records ar ON ar.student_id = s.student_id
LEFT JOIN applications a ON a.student_id = s.student_id
LEFT JOIN offers o ON o.application_id = a.application_id
GROUP BY d.department_id, d.code, d.name;

CREATE OR REPLACE VIEW vw_student_application_summary AS
SELECT
    s.student_id,
    s.register_number,
    u.full_name,
    d.code AS department_code,
    s.graduation_year,
    ar.cgpa,
    ar.is_verified,
    COUNT(DISTINCT a.application_id) AS total_applications,
    COUNT(DISTINCT CASE WHEN a.application_status = 'SHORTLISTED' THEN a.application_id END) AS shortlisted_apps,
    COUNT(DISTINCT CASE WHEN a.application_status = 'IN_PROCESS' THEN a.application_id END) AS in_process_apps,
    COUNT(DISTINCT CASE WHEN a.application_status IN ('SELECTED', 'OFFERED') THEN a.application_id END) AS selected_apps,
    COUNT(DISTINCT o.offer_id) AS total_offers,
    COALESCE(MAX(o.offered_package), 0.00) AS best_offer_package
FROM students s
JOIN users u ON u.user_id = s.user_id
JOIN departments d ON d.department_id = s.department_id
LEFT JOIN academic_records ar ON ar.student_id = s.student_id
LEFT JOIN applications a ON a.student_id = s.student_id
LEFT JOIN offers o ON o.application_id = a.application_id
GROUP BY s.student_id, s.register_number, u.full_name, d.code, s.graduation_year, ar.cgpa, ar.is_verified;
