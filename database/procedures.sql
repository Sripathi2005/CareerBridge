-- =============================================================================
-- CareerBridge - Stored Procedures
-- Run order: schema.sql -> views.sql -> procedures.sql -> triggers.sql -> sample_data.sql
-- Execute via mysql CLI or MySQL Workbench (requires DELIMITER support).
-- =============================================================================

DROP PROCEDURE IF EXISTS sp_generate_placement_statistics;

DELIMITER $$

CREATE PROCEDURE sp_generate_placement_statistics(IN p_graduation_year INT)
BEGIN
    -- Returns per-department rows followed by an OVERALL summary row
    -- for the requested graduation year.
    SELECT
        d.code AS scope,
        COUNT(DISTINCT s.student_id) AS total_students,
        COUNT(DISTINCT a.application_id) AS total_applications,
        COUNT(DISTINCT CASE
            WHEN a.application_status IN ('SELECTED', 'OFFERED')
            THEN s.student_id END) AS placed_students,
        CASE
            WHEN COUNT(DISTINCT s.student_id) = 0 THEN 0.00
            ELSE ROUND(
                COUNT(DISTINCT CASE WHEN a.application_status IN ('SELECTED', 'OFFERED') THEN s.student_id END)
                * 100.0 / COUNT(DISTINCT s.student_id), 2)
        END AS placement_percentage,
        COALESCE(ROUND(AVG(o.offered_package), 2), 0.00) AS avg_package,
        COALESCE(MAX(o.offered_package), 0.00) AS highest_package
    FROM departments d
    LEFT JOIN students s
        ON s.department_id = d.department_id
        AND s.graduation_year = p_graduation_year
    LEFT JOIN applications a ON a.student_id = s.student_id
    LEFT JOIN offers o ON o.application_id = a.application_id
    GROUP BY d.department_id, d.code

    UNION ALL

    SELECT
        'OVERALL' AS scope,
        COUNT(DISTINCT s.student_id) AS total_students,
        COUNT(DISTINCT a.application_id) AS total_applications,
        COUNT(DISTINCT CASE
            WHEN a.application_status IN ('SELECTED', 'OFFERED')
            THEN s.student_id END) AS placed_students,
        CASE
            WHEN COUNT(DISTINCT s.student_id) = 0 THEN 0.00
            ELSE ROUND(
                COUNT(DISTINCT CASE WHEN a.application_status IN ('SELECTED', 'OFFERED') THEN s.student_id END)
                * 100.0 / COUNT(DISTINCT s.student_id), 2)
        END AS placement_percentage,
        COALESCE(ROUND(AVG(o.offered_package), 2), 0.00) AS avg_package,
        COALESCE(MAX(o.offered_package), 0.00) AS highest_package
    FROM students s
    LEFT JOIN applications a ON a.student_id = s.student_id
    LEFT JOIN offers o ON o.application_id = a.application_id
    WHERE s.graduation_year = p_graduation_year;
END $$

DELIMITER ;
