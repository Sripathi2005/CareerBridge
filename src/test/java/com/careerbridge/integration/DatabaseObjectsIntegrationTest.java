package com.careerbridge.integration;

import com.careerbridge.testutil.MysqlScriptExecutor;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;
import java.nio.file.Path;
import java.sql.Connection;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Verifies all MySQL DDL objects (25 tables, unique/FK/CHECK constraints,
 * 4 triggers, 4 views, stored procedure) against real careerbridge_test_db.
 */
@SpringBootTest
@ActiveProfiles("test")
@Tag("integration")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class DatabaseObjectsIntegrationTest {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeAll
    void initializeTestDatabase() throws Exception {
        try (Connection conn = dataSource.getConnection()) {
            MysqlScriptExecutor.executeScript(conn, Path.of("database/schema.sql"));
            MysqlScriptExecutor.executeScript(conn, Path.of("database/views.sql"));
            MysqlScriptExecutor.executeScript(conn, Path.of("database/procedures.sql"));
            MysqlScriptExecutor.executeScript(conn, Path.of("database/triggers.sql"));
            MysqlScriptExecutor.executeScript(conn, Path.of("database/sample_data.sql"));
        }
    }

    @Test
    void allTwentyFiveTablesExist() {
        Integer tableCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = DATABASE() AND table_type = 'BASE TABLE'",
                Integer.class);
        assertThat(tableCount).isEqualTo(25);
    }

    @Test
    @Transactional
    void academicAuditTriggerLogsCgpaChange() {
        jdbcTemplate.update("UPDATE academic_records SET cgpa = 9.50 WHERE student_id = 1");
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM academic_record_audit WHERE student_id = 1 AND new_cgpa = 9.50",
                Integer.class);
        assertThat(count).isGreaterThanOrEqualTo(1);
    }

    @Test
    void applicationsTriggerRejectsExpiredJob() {
        assertThatThrownBy(() -> jdbcTemplate.update(
                "INSERT INTO applications (student_id, job_id, resume_id, application_status, eligibility_result, cgpa_at_apply, active_backlogs_at_apply, history_backlogs_at_apply, academic_verified_at_apply) "
                        + "VALUES (1, 7, 1, 'APPLIED', 'ELIGIBLE', 9.24, 0, 0, TRUE)"))
                .isInstanceOf(DataAccessException.class);
    }

    @Test
    void offersTriggerRejectsNonSelectedApplication() {
        assertThatThrownBy(() -> jdbcTemplate.update(
                "INSERT INTO offers (application_id, offered_package, offer_date, offer_status) "
                        + "VALUES (7, 5.00, CURRENT_DATE, 'PENDING')"))
                .isInstanceOf(DataAccessException.class);
    }

    @Test
    void interviewScheduleTriggerRejectsWithdrawnApplication() {
        assertThatThrownBy(() -> jdbcTemplate.update(
                "INSERT INTO interview_schedules (application_id, round_id, scheduled_at, interview_mode, location_or_link, schedule_status) "
                        + "VALUES (9, 10, '2027-02-01 10:00:00', 'ONLINE', 'https://meet.example/x', 'SCHEDULED')"))
                .isInstanceOf(DataAccessException.class);
    }

    @Test
    void foreignKeyRestrictPreventsDeletingDepartmentWithStudents() {
        assertThatThrownBy(() -> jdbcTemplate.update("DELETE FROM departments WHERE code = 'CSE'"))
                .isInstanceOf(DataAccessException.class);
    }

    @Test
    void uniqueConstraintRejectsDuplicateApplication() {
        assertThatThrownBy(() -> jdbcTemplate.update(
                "INSERT INTO applications (student_id, job_id, resume_id, application_status, eligibility_result, cgpa_at_apply, active_backlogs_at_apply, history_backlogs_at_apply, academic_verified_at_apply) "
                        + "VALUES (1, 1, 1, 'APPLIED', 'ELIGIBLE', 9.24, 0, 0, TRUE)"))
                .isInstanceOf(DataAccessException.class);
    }

    @Test
    void checkConstraintRejectsInvalidCgpaOnMysql8() {
        // Enforced on MySQL 8.0.16+; ignored on MySQL 5.7
        assertThatThrownBy(() -> jdbcTemplate.update(
                "UPDATE academic_records SET cgpa = 11.50 WHERE student_id = 1"))
                .isInstanceOf(DataAccessException.class);
    }

    @Test
    void viewsAndStoredProcedureReturnExpectedSampleResults() {
        Map<String, Object> summary = jdbcTemplate.queryForMap("SELECT * FROM vw_placement_summary");
        assertThat(((Number) summary.get("total_students")).intValue()).isEqualTo(32);
        assertThat(((Number) summary.get("total_companies")).intValue()).isEqualTo(7);
        assertThat(((Number) summary.get("total_offers")).intValue()).isEqualTo(4);

        List<Map<String, Object>> companyRows = jdbcTemplate.queryForList("SELECT * FROM vw_company_wise_selections");
        assertThat(companyRows).hasSize(7);

        List<Map<String, Object>> deptRows = jdbcTemplate.queryForList("SELECT * FROM vw_department_wise_placements");
        assertThat(deptRows).hasSize(6);

        List<Map<String, Object>> studentRows = jdbcTemplate.queryForList("SELECT * FROM vw_student_application_summary");
        assertThat(studentRows).hasSize(32);

        List<Map<String, Object>> procRows = jdbcTemplate.queryForList("CALL sp_generate_placement_statistics(2026)");
        assertThat(procRows).anyMatch(r -> "OVERALL".equals(r.get("scope")));
        assertThat(procRows).anyMatch(r -> "CSE".equals(r.get("scope")));
    }
}
