-- =============================================================================
-- CareerBridge - Database Schema (Single Source of Truth)
-- Target DBMS: MySQL 8.0.16+ (InnoDB, utf8mb4, CHECK constraints enforced)
-- Run order: schema.sql -> views.sql -> procedures.sql -> triggers.sql -> sample_data.sql
-- =============================================================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- Drop in reverse dependency order for clean re-initialization
DROP TABLE IF EXISTS notifications;
DROP TABLE IF EXISTS announcement_years;
DROP TABLE IF EXISTS announcement_departments;
DROP TABLE IF EXISTS announcements;
DROP TABLE IF EXISTS offers;
DROP TABLE IF EXISTS interview_results;
DROP TABLE IF EXISTS interview_schedules;
DROP TABLE IF EXISTS interview_rounds;
DROP TABLE IF EXISTS application_status_history;
DROP TABLE IF EXISTS applications;
DROP TABLE IF EXISTS job_required_skills;
DROP TABLE IF EXISTS eligible_departments;
DROP TABLE IF EXISTS job_eligibility;
DROP TABLE IF EXISTS job_postings;
DROP TABLE IF EXISTS companies;
DROP TABLE IF EXISTS resumes;
DROP TABLE IF EXISTS certifications;
DROP TABLE IF EXISTS student_skills;
DROP TABLE IF EXISTS skills;
DROP TABLE IF EXISTS academic_record_audit;
DROP TABLE IF EXISTS academic_records;
DROP TABLE IF EXISTS students;
DROP TABLE IF EXISTS departments;
DROP TABLE IF EXISTS users;
DROP TABLE IF EXISTS roles;

SET FOREIGN_KEY_CHECKS = 1;

-- =============================================================================
-- IDENTITY
-- =============================================================================

-- 1. roles
CREATE TABLE roles (
    role_id BIGINT NOT NULL AUTO_INCREMENT,
    role_name VARCHAR(50) NOT NULL,
    CONSTRAINT pk_roles PRIMARY KEY (role_id),
    CONSTRAINT uq_roles_name UNIQUE (role_name),
    CONSTRAINT chk_roles_name CHECK (role_name IN ('STUDENT', 'PLACEMENT_OFFICER'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2. users
CREATE TABLE users (
    user_id BIGINT NOT NULL AUTO_INCREMENT,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role_id BIGINT NOT NULL,
    account_status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_users PRIMARY KEY (user_id),
    CONSTRAINT uq_users_email UNIQUE (email),
    CONSTRAINT fk_users_role FOREIGN KEY (role_id) REFERENCES roles (role_id) ON DELETE RESTRICT,
    CONSTRAINT chk_users_status CHECK (account_status IN ('ACTIVE', 'INACTIVE', 'PENDING'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. departments
CREATE TABLE departments (
    department_id BIGINT NOT NULL AUTO_INCREMENT,
    code VARCHAR(20) NOT NULL,
    name VARCHAR(120) NOT NULL,
    CONSTRAINT pk_departments PRIMARY KEY (department_id),
    CONSTRAINT uq_departments_code UNIQUE (code),
    CONSTRAINT uq_departments_name UNIQUE (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- STUDENT
-- =============================================================================

-- 4. students
CREATE TABLE students (
    student_id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    register_number VARCHAR(40) NOT NULL,
    department_id BIGINT NOT NULL,
    phone VARCHAR(20) NULL,
    date_of_birth DATE NULL,
    graduation_year INT NOT NULL,
    address VARCHAR(500) NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_students PRIMARY KEY (student_id),
    CONSTRAINT uq_students_user UNIQUE (user_id),
    CONSTRAINT uq_students_register_number UNIQUE (register_number),
    CONSTRAINT fk_students_user FOREIGN KEY (user_id) REFERENCES users (user_id) ON DELETE RESTRICT,
    CONSTRAINT fk_students_department FOREIGN KEY (department_id) REFERENCES departments (department_id) ON DELETE RESTRICT,
    CONSTRAINT chk_students_grad_year CHECK (graduation_year BETWEEN 2000 AND 2100)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_students_dept_year ON students (department_id, graduation_year);

-- 5. academic_records (one-to-one with students)
CREATE TABLE academic_records (
    academic_id BIGINT NOT NULL AUTO_INCREMENT,
    student_id BIGINT NOT NULL,
    cgpa DECIMAL(4,2) NOT NULL,
    active_backlogs INT NOT NULL DEFAULT 0,
    history_backlogs INT NOT NULL DEFAULT 0,
    tenth_percentage DECIMAL(5,2) NOT NULL,
    twelfth_percentage DECIMAL(5,2) NOT NULL,
    is_verified BOOLEAN NOT NULL DEFAULT FALSE,
    verified_by BIGINT NULL,
    verified_at DATETIME NULL,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT pk_academic_records PRIMARY KEY (academic_id),
    CONSTRAINT uq_academic_records_student UNIQUE (student_id),
    CONSTRAINT fk_academic_records_student FOREIGN KEY (student_id) REFERENCES students (student_id) ON DELETE RESTRICT,
    CONSTRAINT fk_academic_records_verified_by FOREIGN KEY (verified_by) REFERENCES users (user_id) ON DELETE RESTRICT,
    CONSTRAINT chk_academic_cgpa CHECK (cgpa >= 0.00 AND cgpa <= 10.00),
    CONSTRAINT chk_academic_active_backlogs CHECK (active_backlogs >= 0),
    CONSTRAINT chk_academic_history_backlogs CHECK (history_backlogs >= 0),
    CONSTRAINT chk_academic_tenth CHECK (tenth_percentage >= 0.00 AND tenth_percentage <= 100.00),
    CONSTRAINT chk_academic_twelfth CHECK (twelfth_percentage >= 0.00 AND twelfth_percentage <= 100.00)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 6. academic_record_audit (populated by trigger trg_academic_records_after_update)
CREATE TABLE academic_record_audit (
    audit_id BIGINT NOT NULL AUTO_INCREMENT,
    student_id BIGINT NOT NULL,
    old_cgpa DECIMAL(4,2) NULL,
    new_cgpa DECIMAL(4,2) NULL,
    old_active_backlogs INT NULL,
    new_active_backlogs INT NULL,
    old_history_backlogs INT NULL,
    new_history_backlogs INT NULL,
    changed_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_academic_record_audit PRIMARY KEY (audit_id),
    CONSTRAINT fk_academic_audit_student FOREIGN KEY (student_id) REFERENCES students (student_id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 7. skills
CREATE TABLE skills (
    skill_id BIGINT NOT NULL AUTO_INCREMENT,
    skill_name VARCHAR(80) NOT NULL,
    CONSTRAINT pk_skills PRIMARY KEY (skill_id),
    CONSTRAINT uq_skills_name UNIQUE (skill_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 8. student_skills
CREATE TABLE student_skills (
    student_id BIGINT NOT NULL,
    skill_id BIGINT NOT NULL,
    proficiency VARCHAR(20) NOT NULL,
    CONSTRAINT pk_student_skills PRIMARY KEY (student_id, skill_id),
    CONSTRAINT fk_student_skills_student FOREIGN KEY (student_id) REFERENCES students (student_id) ON DELETE CASCADE,
    CONSTRAINT fk_student_skills_skill FOREIGN KEY (skill_id) REFERENCES skills (skill_id) ON DELETE RESTRICT,
    CONSTRAINT chk_student_skills_proficiency CHECK (proficiency IN ('BEGINNER', 'INTERMEDIATE', 'ADVANCED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 9. certifications
CREATE TABLE certifications (
    certification_id BIGINT NOT NULL AUTO_INCREMENT,
    student_id BIGINT NOT NULL,
    title VARCHAR(150) NOT NULL,
    issuer VARCHAR(150) NOT NULL,
    issue_date DATE NOT NULL,
    credential_url VARCHAR(500) NULL,
    CONSTRAINT pk_certifications PRIMARY KEY (certification_id),
    CONSTRAINT fk_certifications_student FOREIGN KEY (student_id) REFERENCES students (student_id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 10. resumes (metadata only; actual files stored on disk outside static resources)
CREATE TABLE resumes (
    resume_id BIGINT NOT NULL AUTO_INCREMENT,
    student_id BIGINT NOT NULL,
    original_filename VARCHAR(255) NOT NULL,
    stored_filename VARCHAR(255) NOT NULL,
    relative_path VARCHAR(500) NOT NULL,
    content_type VARCHAR(120) NOT NULL,
    file_size_bytes BIGINT NOT NULL,
    is_primary BOOLEAN NOT NULL DEFAULT FALSE,
    uploaded_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_resumes PRIMARY KEY (resume_id),
    CONSTRAINT uq_resumes_stored_filename UNIQUE (stored_filename),
    CONSTRAINT fk_resumes_student FOREIGN KEY (student_id) REFERENCES students (student_id) ON DELETE RESTRICT,
    CONSTRAINT chk_resumes_size CHECK (file_size_bytes > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- COMPANY AND JOBS
-- =============================================================================

-- 11. companies
CREATE TABLE companies (
    company_id BIGINT NOT NULL AUTO_INCREMENT,
    company_name VARCHAR(150) NOT NULL,
    industry VARCHAR(100) NOT NULL,
    website VARCHAR(255) NULL,
    location VARCHAR(150) NOT NULL,
    description TEXT NULL,
    contact_person VARCHAR(120) NULL,
    contact_email VARCHAR(150) NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_companies PRIMARY KEY (company_id),
    CONSTRAINT uq_companies_name UNIQUE (company_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 12. job_postings (packages in LPA)
CREATE TABLE job_postings (
    job_id BIGINT NOT NULL AUTO_INCREMENT,
    company_id BIGINT NOT NULL,
    job_title VARCHAR(150) NOT NULL,
    job_description TEXT NOT NULL,
    job_location VARCHAR(150) NOT NULL,
    employment_type VARCHAR(25) NOT NULL,
    package_min DECIMAL(10,2) NOT NULL,
    package_max DECIMAL(10,2) NOT NULL,
    graduation_year INT NOT NULL,
    application_deadline DATETIME NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    created_by BIGINT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT pk_job_postings PRIMARY KEY (job_id),
    CONSTRAINT fk_job_postings_company FOREIGN KEY (company_id) REFERENCES companies (company_id) ON DELETE RESTRICT,
    CONSTRAINT fk_job_postings_created_by FOREIGN KEY (created_by) REFERENCES users (user_id) ON DELETE RESTRICT,
    CONSTRAINT chk_job_employment_type CHECK (employment_type IN ('FULL_TIME', 'INTERNSHIP', 'INTERNSHIP_PPO')),
    CONSTRAINT chk_job_package_min CHECK (package_min >= 0),
    CONSTRAINT chk_job_package_range CHECK (package_max >= package_min),
    CONSTRAINT chk_job_status CHECK (status IN ('DRAFT', 'PUBLISHED', 'CLOSED', 'CANCELLED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_job_postings_status_deadline ON job_postings (status, application_deadline);

-- 13. job_eligibility (one-to-one with job_postings)
CREATE TABLE job_eligibility (
    eligibility_id BIGINT NOT NULL AUTO_INCREMENT,
    job_id BIGINT NOT NULL,
    min_cgpa DECIMAL(4,2) NOT NULL DEFAULT 0.00,
    max_active_backlogs INT NOT NULL DEFAULT 0,
    max_history_backlogs INT NULL,
    min_tenth_percentage DECIMAL(5,2) NULL,
    min_twelfth_percentage DECIMAL(5,2) NULL,
    CONSTRAINT pk_job_eligibility PRIMARY KEY (eligibility_id),
    CONSTRAINT uq_job_eligibility_job UNIQUE (job_id),
    CONSTRAINT fk_job_eligibility_job FOREIGN KEY (job_id) REFERENCES job_postings (job_id) ON DELETE CASCADE,
    CONSTRAINT chk_elig_min_cgpa CHECK (min_cgpa >= 0.00 AND min_cgpa <= 10.00),
    CONSTRAINT chk_elig_max_active_backlogs CHECK (max_active_backlogs >= 0),
    CONSTRAINT chk_elig_max_history_backlogs CHECK (max_history_backlogs IS NULL OR max_history_backlogs >= 0),
    CONSTRAINT chk_elig_min_tenth CHECK (min_tenth_percentage IS NULL OR (min_tenth_percentage >= 0.00 AND min_tenth_percentage <= 100.00)),
    CONSTRAINT chk_elig_min_twelfth CHECK (min_twelfth_percentage IS NULL OR (min_twelfth_percentage >= 0.00 AND min_twelfth_percentage <= 100.00))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 14. eligible_departments (empty for a job means ALL departments are eligible)
CREATE TABLE eligible_departments (
    job_id BIGINT NOT NULL,
    department_id BIGINT NOT NULL,
    CONSTRAINT pk_eligible_departments PRIMARY KEY (job_id, department_id),
    CONSTRAINT fk_eligible_dept_job FOREIGN KEY (job_id) REFERENCES job_postings (job_id) ON DELETE CASCADE,
    CONSTRAINT fk_eligible_dept_department FOREIGN KEY (department_id) REFERENCES departments (department_id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 15. job_required_skills
CREATE TABLE job_required_skills (
    job_id BIGINT NOT NULL,
    skill_id BIGINT NOT NULL,
    CONSTRAINT pk_job_required_skills PRIMARY KEY (job_id, skill_id),
    CONSTRAINT fk_job_req_skills_job FOREIGN KEY (job_id) REFERENCES job_postings (job_id) ON DELETE CASCADE,
    CONSTRAINT fk_job_req_skills_skill FOREIGN KEY (skill_id) REFERENCES skills (skill_id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- APPLICATIONS
-- =============================================================================

-- 16. applications (includes eligibility snapshot columns for audit)
CREATE TABLE applications (
    application_id BIGINT NOT NULL AUTO_INCREMENT,
    student_id BIGINT NOT NULL,
    job_id BIGINT NOT NULL,
    resume_id BIGINT NOT NULL,
    application_status VARCHAR(25) NOT NULL DEFAULT 'APPLIED',
    eligibility_result VARCHAR(20) NOT NULL,
    eligibility_reasons TEXT NULL,
    cgpa_at_apply DECIMAL(4,2) NOT NULL,
    active_backlogs_at_apply INT NOT NULL,
    history_backlogs_at_apply INT NOT NULL,
    academic_verified_at_apply BOOLEAN NOT NULL,
    applied_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_applications PRIMARY KEY (application_id),
    CONSTRAINT uq_applications_student_job UNIQUE (student_id, job_id),
    CONSTRAINT fk_applications_student FOREIGN KEY (student_id) REFERENCES students (student_id) ON DELETE RESTRICT,
    CONSTRAINT fk_applications_job FOREIGN KEY (job_id) REFERENCES job_postings (job_id) ON DELETE RESTRICT,
    CONSTRAINT fk_applications_resume FOREIGN KEY (resume_id) REFERENCES resumes (resume_id) ON DELETE RESTRICT,
    CONSTRAINT chk_applications_status CHECK (application_status IN (
        'APPLIED', 'SHORTLISTED', 'IN_PROCESS', 'SELECTED', 'NOT_SELECTED', 'WITHDRAWN', 'OFFERED'
    )),
    CONSTRAINT chk_applications_eligibility_result CHECK (eligibility_result IN ('ELIGIBLE', 'NOT_ELIGIBLE'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_applications_job_status ON applications (job_id, application_status);
CREATE INDEX idx_applications_student ON applications (student_id);

-- 17. application_status_history (written only by ApplicationService.changeStatus)
CREATE TABLE application_status_history (
    history_id BIGINT NOT NULL AUTO_INCREMENT,
    application_id BIGINT NOT NULL,
    old_status VARCHAR(25) NULL,
    new_status VARCHAR(25) NOT NULL,
    changed_by BIGINT NOT NULL,
    remarks VARCHAR(500) NULL,
    changed_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_application_status_history PRIMARY KEY (history_id),
    CONSTRAINT fk_app_history_application FOREIGN KEY (application_id) REFERENCES applications (application_id) ON DELETE RESTRICT,
    CONSTRAINT fk_app_history_changed_by FOREIGN KEY (changed_by) REFERENCES users (user_id) ON DELETE RESTRICT,
    CONSTRAINT chk_app_history_old_status CHECK (old_status IS NULL OR old_status IN (
        'APPLIED', 'SHORTLISTED', 'IN_PROCESS', 'SELECTED', 'NOT_SELECTED', 'WITHDRAWN', 'OFFERED'
    )),
    CONSTRAINT chk_app_history_new_status CHECK (new_status IN (
        'APPLIED', 'SHORTLISTED', 'IN_PROCESS', 'SELECTED', 'NOT_SELECTED', 'WITHDRAWN', 'OFFERED'
    ))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- INTERVIEWS
-- =============================================================================

-- 18. interview_rounds
CREATE TABLE interview_rounds (
    round_id BIGINT NOT NULL AUTO_INCREMENT,
    job_id BIGINT NOT NULL,
    round_number INT NOT NULL,
    round_name VARCHAR(120) NOT NULL,
    description TEXT NULL,
    CONSTRAINT pk_interview_rounds PRIMARY KEY (round_id),
    CONSTRAINT uq_interview_rounds_job_number UNIQUE (job_id, round_number),
    CONSTRAINT fk_interview_rounds_job FOREIGN KEY (job_id) REFERENCES job_postings (job_id) ON DELETE RESTRICT,
    CONSTRAINT chk_interview_round_number CHECK (round_number >= 1)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 19. interview_schedules
CREATE TABLE interview_schedules (
    schedule_id BIGINT NOT NULL AUTO_INCREMENT,
    application_id BIGINT NOT NULL,
    round_id BIGINT NOT NULL,
    scheduled_at DATETIME NOT NULL,
    interview_mode VARCHAR(20) NOT NULL,
    location_or_link VARCHAR(500) NOT NULL,
    schedule_status VARCHAR(20) NOT NULL DEFAULT 'SCHEDULED',
    CONSTRAINT pk_interview_schedules PRIMARY KEY (schedule_id),
    CONSTRAINT uq_interview_schedules_app_round UNIQUE (application_id, round_id),
    CONSTRAINT fk_interview_sched_application FOREIGN KEY (application_id) REFERENCES applications (application_id) ON DELETE RESTRICT,
    CONSTRAINT fk_interview_sched_round FOREIGN KEY (round_id) REFERENCES interview_rounds (round_id) ON DELETE RESTRICT,
    CONSTRAINT chk_interview_mode CHECK (interview_mode IN ('ONLINE', 'OFFLINE')),
    CONSTRAINT chk_interview_sched_status CHECK (schedule_status IN ('SCHEDULED', 'COMPLETED', 'CANCELLED', 'RESCHEDULED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_interview_schedules_at ON interview_schedules (scheduled_at);

-- 20. interview_results
CREATE TABLE interview_results (
    result_id BIGINT NOT NULL AUTO_INCREMENT,
    schedule_id BIGINT NOT NULL,
    result VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    feedback TEXT NULL,
    is_published BOOLEAN NOT NULL DEFAULT FALSE,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT pk_interview_results PRIMARY KEY (result_id),
    CONSTRAINT uq_interview_results_schedule UNIQUE (schedule_id),
    CONSTRAINT fk_interview_results_schedule FOREIGN KEY (schedule_id) REFERENCES interview_schedules (schedule_id) ON DELETE RESTRICT,
    CONSTRAINT chk_interview_result CHECK (result IN ('PENDING', 'PASSED', 'FAILED', 'ON_HOLD'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- OFFERS
-- =============================================================================

-- 21. offers
CREATE TABLE offers (
    offer_id BIGINT NOT NULL AUTO_INCREMENT,
    application_id BIGINT NOT NULL,
    offered_package DECIMAL(10,2) NOT NULL,
    offer_date DATE NOT NULL,
    joining_date DATE NULL,
    offer_expiry_date DATE NULL,
    offer_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    responded_at DATETIME NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_offers PRIMARY KEY (offer_id),
    CONSTRAINT uq_offers_application UNIQUE (application_id),
    CONSTRAINT fk_offers_application FOREIGN KEY (application_id) REFERENCES applications (application_id) ON DELETE RESTRICT,
    CONSTRAINT chk_offers_package CHECK (offered_package >= 0),
    CONSTRAINT chk_offers_status CHECK (offer_status IN ('PENDING', 'ACCEPTED', 'DECLINED', 'EXPIRED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- COMMUNICATION
-- =============================================================================

-- 22. announcements
CREATE TABLE announcements (
    announcement_id BIGINT NOT NULL AUTO_INCREMENT,
    title VARCHAR(200) NOT NULL,
    message TEXT NOT NULL,
    target_scope VARCHAR(30) NOT NULL,
    created_by BIGINT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_announcements PRIMARY KEY (announcement_id),
    CONSTRAINT fk_announcements_created_by FOREIGN KEY (created_by) REFERENCES users (user_id) ON DELETE RESTRICT,
    CONSTRAINT chk_announcements_scope CHECK (target_scope IN ('ALL', 'DEPARTMENTS', 'YEARS', 'DEPARTMENTS_AND_YEARS'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 23. announcement_departments
CREATE TABLE announcement_departments (
    announcement_id BIGINT NOT NULL,
    department_id BIGINT NOT NULL,
    CONSTRAINT pk_announcement_departments PRIMARY KEY (announcement_id, department_id),
    CONSTRAINT fk_ann_dept_announcement FOREIGN KEY (announcement_id) REFERENCES announcements (announcement_id) ON DELETE CASCADE,
    CONSTRAINT fk_ann_dept_department FOREIGN KEY (department_id) REFERENCES departments (department_id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 24. announcement_years
CREATE TABLE announcement_years (
    announcement_id BIGINT NOT NULL,
    graduation_year INT NOT NULL,
    CONSTRAINT pk_announcement_years PRIMARY KEY (announcement_id, graduation_year),
    CONSTRAINT fk_ann_years_announcement FOREIGN KEY (announcement_id) REFERENCES announcements (announcement_id) ON DELETE CASCADE,
    CONSTRAINT chk_ann_years_grad_year CHECK (graduation_year BETWEEN 2000 AND 2100)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 25. notifications
CREATE TABLE notifications (
    notification_id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    title VARCHAR(200) NOT NULL,
    message TEXT NOT NULL,
    type VARCHAR(30) NOT NULL,
    reference_type VARCHAR(50) NULL,
    reference_id BIGINT NULL,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_notifications PRIMARY KEY (notification_id),
    CONSTRAINT fk_notifications_user FOREIGN KEY (user_id) REFERENCES users (user_id) ON DELETE RESTRICT,
    CONSTRAINT chk_notifications_type CHECK (type IN (
        'JOB_PUBLISHED', 'ANNOUNCEMENT', 'APPLICATION_STATUS',
        'INTERVIEW_SCHEDULED', 'INTERVIEW_RESULT', 'OFFER'
    ))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_notifications_user_read ON notifications (user_id, is_read);
