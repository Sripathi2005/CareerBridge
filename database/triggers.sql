-- =============================================================================
-- CareerBridge - Database Triggers (Defense in Depth)
-- Run order: schema.sql -> views.sql -> procedures.sql -> triggers.sql -> sample_data.sql
--
-- IMPORTANT DESIGN NOTE:
-- Application status history is written ONLY by ApplicationService.changeStatus(...)
-- in the Java service layer, NOT by a database trigger. A trigger cannot know which
-- authenticated user (changed_by) performed the transition.
-- =============================================================================

DROP TRIGGER IF EXISTS trg_academic_records_after_update;
DROP TRIGGER IF EXISTS trg_applications_before_insert;
DROP TRIGGER IF EXISTS trg_offers_before_insert;
DROP TRIGGER IF EXISTS trg_interview_schedules_before_insert;

DELIMITER $$

-- 1. Audit academic record changes (CGPA / backlogs)
CREATE TRIGGER trg_academic_records_after_update
AFTER UPDATE ON academic_records
FOR EACH ROW
BEGIN
    IF (OLD.cgpa <> NEW.cgpa)
       OR (OLD.active_backlogs <> NEW.active_backlogs)
       OR (OLD.history_backlogs <> NEW.history_backlogs) THEN
        INSERT INTO academic_record_audit (
            student_id,
            old_cgpa, new_cgpa,
            old_active_backlogs, new_active_backlogs,
            old_history_backlogs, new_history_backlogs,
            changed_at
        ) VALUES (
            NEW.student_id,
            OLD.cgpa, NEW.cgpa,
            OLD.active_backlogs, NEW.active_backlogs,
            OLD.history_backlogs, NEW.history_backlogs,
            NOW()
        );
    END IF;
END $$

-- 2. Reject application inserts for non-PUBLISHED or expired jobs (defense in depth)
CREATE TRIGGER trg_applications_before_insert
BEFORE INSERT ON applications
FOR EACH ROW
BEGIN
    DECLARE v_status VARCHAR(20);
    DECLARE v_deadline DATETIME;

    SELECT status, application_deadline
      INTO v_status, v_deadline
    FROM job_postings
    WHERE job_id = NEW.job_id;

    IF v_status <> 'PUBLISHED' THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Cannot apply: job posting is not PUBLISHED.';
    END IF;

    IF v_deadline < NOW() THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Cannot apply: job application deadline has passed.';
    END IF;
END $$

-- 3. Reject offer inserts unless the application is in SELECTED status
CREATE TRIGGER trg_offers_before_insert
BEFORE INSERT ON offers
FOR EACH ROW
BEGIN
    DECLARE v_app_status VARCHAR(25);

    SELECT application_status
      INTO v_app_status
    FROM applications
    WHERE application_id = NEW.application_id;

    IF v_app_status <> 'SELECTED' THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Cannot create offer: application must be in SELECTED status.';
    END IF;
END $$

-- 4. Reject interview schedules for WITHDRAWN or NOT_SELECTED applications
CREATE TRIGGER trg_interview_schedules_before_insert
BEFORE INSERT ON interview_schedules
FOR EACH ROW
BEGIN
    DECLARE v_app_status VARCHAR(25);

    SELECT application_status
      INTO v_app_status
    FROM applications
    WHERE application_id = NEW.application_id;

    IF v_app_status IN ('WITHDRAWN', 'NOT_SELECTED') THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Cannot schedule interview: application is WITHDRAWN or NOT_SELECTED.';
    END IF;
END $$

DELIMITER ;
