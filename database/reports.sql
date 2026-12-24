-- =============================================================================
-- CareerBridge - DBMS Showcase Reports & SQL Concept Demonstrations
-- Every query below demonstrates a core SQL/DBMS concept with explanations.
-- =============================================================================

-- 1. INNER JOIN: List all verified students with their department and CGPA.
SELECT s.register_number, u.full_name, d.code AS department, ar.cgpa, ar.active_backlogs
FROM students s
INNER JOIN users u ON u.user_id = s.user_id
INNER JOIN departments d ON d.department_id = s.department_id
INNER JOIN academic_records ar ON ar.student_id = s.student_id
WHERE ar.is_verified = TRUE
ORDER BY ar.cgpa DESC;

-- 2. LEFT JOIN: Find students who have NOT submitted any job applications yet.
SELECT s.register_number, u.full_name, d.code AS department, s.graduation_year
FROM students s
INNER JOIN users u ON u.user_id = s.user_id
INNER JOIN departments d ON d.department_id = s.department_id
LEFT JOIN applications a ON a.student_id = s.student_id
WHERE a.application_id IS NULL
ORDER BY s.register_number;

-- 3. 4+ Table JOIN: Full placement offer sheet across 6 tables.
SELECT
    s.register_number,
    u.full_name,
    d.code AS dept,
    c.company_name,
    j.job_title,
    o.offered_package,
    o.offer_status
FROM offers o
INNER JOIN applications a ON a.application_id = o.application_id
INNER JOIN students s ON s.student_id = a.student_id
INNER JOIN users u ON u.user_id = s.user_id
INNER JOIN departments d ON d.department_id = s.department_id
INNER JOIN job_postings j ON j.job_id = a.job_id
INNER JOIN companies c ON c.company_id = j.company_id
ORDER BY o.offered_package DESC;

-- 4. Scalar Subquery: Compare each student's CGPA against the campus average.
SELECT
    s.register_number,
    u.full_name,
    ar.cgpa,
    ROUND((SELECT AVG(cgpa) FROM academic_records), 2) AS campus_avg_cgpa,
    ROUND(ar.cgpa - (SELECT AVG(cgpa) FROM academic_records), 2) AS diff_from_avg
FROM students s
JOIN users u ON u.user_id = s.user_id
JOIN academic_records ar ON ar.student_id = s.student_id
ORDER BY diff_from_avg DESC;

-- 5. Correlated Subquery: Students whose CGPA exceeds their OWN department average.
SELECT s.register_number, u.full_name, d.code, ar.cgpa
FROM students s
JOIN users u ON u.user_id = s.user_id
JOIN departments d ON d.department_id = s.department_id
JOIN academic_records ar ON ar.student_id = s.student_id
WHERE ar.cgpa > (
    SELECT AVG(ar2.cgpa)
    FROM academic_records ar2
    JOIN students s2 ON s2.student_id = ar2.student_id
    WHERE s2.department_id = s.department_id
)
ORDER BY d.code, ar.cgpa DESC;

-- 6. EXISTS: Companies that currently have at least one PUBLISHED drive.
SELECT c.company_name, c.industry, c.location
FROM companies c
WHERE EXISTS (
    SELECT 1
    FROM job_postings j
    WHERE j.company_id = c.company_id
      AND j.status = 'PUBLISHED'
);

-- 7. NOT EXISTS: Active verified students who have zero offers so far.
SELECT s.register_number, u.full_name, d.code
FROM students s
JOIN users u ON u.user_id = s.user_id
JOIN departments d ON d.department_id = s.department_id
JOIN academic_records ar ON ar.student_id = s.student_id
WHERE u.account_status = 'ACTIVE'
  AND ar.is_verified = TRUE
  AND NOT EXISTS (
      SELECT 1
      FROM applications a
      JOIN offers o ON o.application_id = a.application_id
      WHERE a.student_id = s.student_id
  );

-- 8. GROUP BY ... HAVING: Job drives receiving at least 3 applications.
SELECT c.company_name, j.job_title, COUNT(a.application_id) AS application_count
FROM job_postings j
JOIN companies c ON c.company_id = j.company_id
LEFT JOIN applications a ON a.job_id = j.job_id
GROUP BY j.job_id, c.company_name, j.job_title
HAVING COUNT(a.application_id) >= 3
ORDER BY application_count DESC;

-- 9. Aggregate Functions (COUNT, SUM, AVG, MAX, MIN): Package statistics per department.
SELECT
    d.code AS department,
    COUNT(o.offer_id) AS offer_count,
    COALESCE(SUM(o.offered_package), 0) AS total_package_value,
    COALESCE(ROUND(AVG(o.offered_package), 2), 0) AS avg_package,
    COALESCE(MAX(o.offered_package), 0) AS max_package,
    COALESCE(MIN(o.offered_package), 0) AS min_package
FROM departments d
LEFT JOIN students s ON s.department_id = d.department_id
LEFT JOIN applications a ON a.student_id = s.student_id
LEFT JOIN offers o ON o.application_id = a.application_id
GROUP BY d.department_id, d.code
ORDER BY avg_package DESC;

-- 10. Window Function (MySQL 8.0+): Rank offered students by highest package.
SELECT
    s.register_number,
    u.full_name,
    d.code AS department,
    c.company_name,
    o.offered_package,
    RANK() OVER (ORDER BY o.offered_package DESC) AS package_rank,
    DENSE_RANK() OVER (PARTITION BY d.code ORDER BY o.offered_package DESC) AS dept_rank
FROM offers o
JOIN applications a ON a.application_id = o.application_id
JOIN students s ON s.student_id = a.student_id
JOIN users u ON u.user_id = s.user_id
JOIN departments d ON d.department_id = s.department_id
JOIN job_postings j ON j.job_id = a.job_id
JOIN companies c ON c.company_id = j.company_id
ORDER BY package_rank, s.register_number;

-- 11. Index Demonstration with EXPLAIN (uses idx_applications_job_status and idx_job_postings_status_deadline).
EXPLAIN
SELECT a.application_id, a.student_id, a.application_status
FROM applications a
WHERE a.job_id = 1 AND a.application_status = 'SHORTLISTED';

EXPLAIN
SELECT job_id, job_title, application_deadline
FROM job_postings
WHERE status = 'PUBLISHED' AND application_deadline >= NOW();

-- 12. Transaction Demonstration: START TRANSACTION / SAVEPOINT / ROLLBACK TO SAVEPOINT / COMMIT.
START TRANSACTION;
    -- Step A: Insert a temporary skill
    INSERT INTO skills (skill_name) VALUES ('__TEMP_TX_DEMO_SKILL__');
    SAVEPOINT after_temp_skill;

    -- Step B: Attempt a change we choose to undo
    UPDATE skills SET skill_name = '__TEMP_TX_UPDATED__' WHERE skill_name = '__TEMP_TX_DEMO_SKILL__';
    ROLLBACK TO SAVEPOINT after_temp_skill;

    -- Step C: Clean up the demo row before committing
    DELETE FROM skills WHERE skill_name = '__TEMP_TX_DEMO_SKILL__';
COMMIT;
