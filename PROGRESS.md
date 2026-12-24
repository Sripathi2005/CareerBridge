# CareerBridge – Build Progress

Last updated: 2026-12-24

## Environment Findings
- **Java**: JetBrains Runtime `21.0.10` (`C:\Program Files\JetBrains\IntelliJ IDEA 2025.3.3\jbr`) and Oracle JDK `24.0.1`. Project compiles with `release 21`.
- **Maven**: Bundled Maven 3 from IntelliJ IDEA (`C:\Program Files\JetBrains\IntelliJ IDEA 2025.3.3\plugins\maven\lib\maven3\bin\mvn.cmd`); `mvn` is not on system PATH.
- **MySQL**: Running Windows service is `MySQL57` (**MySQL Server 5.7.44**, listening on `127.0.0.1:3306`).
  - Passwordless `root@localhost` access was denied (`ERROR 1045 (28000)`), and no `DB_*` / `MYSQL*` environment variables were set.
  - Because live DB credentials were unavailable and the running server is 5.7.44 rather than 8.0.16+, all application code, SQL deliverables, unit tests, and real-MySQL integration tests were built completely, while live MySQL execution is explicitly marked **Not Verified** below.

## Defaults Chosen
- Primary key type: signed `BIGINT AUTO_INCREMENT` consistently across all 25 tables (clean `Long` mapping in Hibernate 6 with `ddl-auto=validate`).
- Spring Boot `3.4.5`, Thymeleaf Layout Dialect `3.4.0`, no Lombok (explicit getters/setters for viva clarity).
- Public registration always forces `ROLE_STUDENT` and `ACTIVE` account status.
- Editing a published job drive after applications exist locks eligibility criteria, company, and graduation year to preserve fairness and audit integrity.
- Declined/expired offers leave their parent application in `OFFERED` status (documented design decision).
- `application_status_history` is written exclusively by `ApplicationService.changeStatus(...)` (never a trigger) because a DB trigger cannot know `changed_by`.

## Phase Status

### Phase 1 – Foundation
- [x] `pom.xml`, `.gitignore`, `application.properties`, `application-test.properties`
- [x] `database/schema.sql` (25 tables, PK/FK/UNIQUE/CHECK constraints, all 6 required indexes)
- [x] 13 enums, all JPA entities, all Spring Data JPA repositories, base exceptions
- [x] Base Thymeleaf layout (`layout/base.html`), reusable fragments (`sidebar`, `topbar`, `alerts`, `pagination`, `badges`, `confirm-modal`, `empty-state`, `form-field`), CSS/JS
- [x] `MysqlScriptExecutor` test helper + `SchemaValidationSmokeTest`
- [ ] Live MySQL `ddl-auto=validate` startup & `SchemaValidationSmokeTest` (pending MySQL credentials / MySQL 8.0)

### Phase 2 – Auth and Security
- [x] `CustomUserDetails`, `CustomUserDetailsService`, `RoleBasedAuthSuccessHandler`, `CustomAuthFailureHandler`, `SecurityContextHelper`
- [x] `SecurityConfig` (BCrypt, form login, CSRF enabled, session fixation `migrateSession`, role guards, logout)
- [x] `OfficerBootstrapRunner` (env-var driven, no hardcoded production password)
- [x] `GlobalModelAttributes` (live topbar user name & unread notification count)
- [x] `GlobalExceptionHandler` + friendly `403`, `404`, `500` error pages
- [x] `StudentRegistrationDto`, `AuthService`, `HomeController`, `AuthController`
- [x] `auth/login.html`, `auth/register.html`, `auth/access-denied.html`, `auth/inactive.html`
- [ ] `AuthIntegrationTest` (written, tagged `@Tag("integration")`, pending real MySQL)

### Phase 3 – Students and Departments
- [x] `DepartmentDto`, `DepartmentService`, `OfficerDepartmentController` + list/edit templates (delete blocked if students exist)
- [x] `StudentProfileDto`, `AcademicRecordDto`, `StudentSkillDto`, `CertificationDto`, `OfficerStudentFormDto`
- [x] `FileStorageService` (UUID naming, PDF/DOC/DOCX, 2 MB limit, content type + PDF magic bytes `%PDF-`, path traversal block)
- [x] `StudentService` (profile update, academic save resetting `is_verified`, officer verify/revoke, skills/certifications, resumes, profile completion %)
- [x] `StudentProfileController`, `ResumeDownloadController` (authenticated owner/officer check), `OfficerStudentController` + all templates
- [x] `FileStorageServiceTest` verified (`4/4` passing)

### Phase 4 – Companies and Jobs
- [x] `CompanyDto`, `CompanyService`, `OfficerCompanyController` + list/form/detail templates
- [x] `JobPostingDto` (tabbed form: Drive Details, Eligibility Criteria, Required Skills), `JobPostingService`, `OfficerJobController`
- [x] Draft/Publish/Close/Cancel lifecycle; publish validates eligibility & sends `JOB_PUBLISHED` notifications; locks criteria once applications exist
- [x] Company & job templates (`list`, `form`, `detail`, `eligibility`)

### Phase 5 – Eligibility and Applications
- [x] `EligibilityResult`, `EligibilityService` (pure unit-testable engine collecting ALL failure reasons; empty eligible departments = all allowed)
- [x] `ApplicationStatusTransitionValidator` (exact state machine)
- [x] `ApplicationService` (transactional submit with eligibility snapshot + history + notification; duplicate protection; single `changeStatus(...)`; student withdrawal rules)
- [x] `StudentDriveController`, `StudentApplicationController`, `OfficerApplicationController` + all templates
- [x] `EligibilityServiceTest` (`10/10` passing), `ApplicationStatusTransitionValidatorTest` (`3/3` passing)

### Phase 6 – Interviews and Offers
- [x] `InterviewService` (rounds per job, schedule moving `SHORTLISTED → IN_PROCESS`, reschedule, result recording, publish flag hiding unpublished results)
- [x] `OfferService` (`SELECTED → OFFERED` via `changeStatus`, multiple offers across jobs, student accept/decline ownership check, hourly `@Scheduled` + lazy read expiry)
- [x] `OfficerInterviewController`, `StudentInterviewController`, `OfficerOfferController`, `StudentOfferController` + all templates

### Phase 7 – Communication, Analytics, and SQL Deliverables
- [x] `NotificationService`, `NotificationController` (mark read, mark all read, shared template)
- [x] `AnnouncementService`, `OfficerAnnouncementController` (targeted fan-out: `ALL`, `DEPARTMENTS`, `YEARS`, `DEPARTMENTS_AND_YEARS`)
- [x] `CsvExporter` (RFC 4180 escaping) + `CsvExporterTest` (`1/1` passing)
- [x] `AnalyticsService` (native SQL queries, `vw_company_wise_selections`, `CALL sp_generate_placement_statistics(...)`)
- [x] `OfficerAnalyticsController` (JSON endpoints for Chart.js + 4 CSV exports)
- [x] `StudentDashboardController` & `OfficerDashboardController` (all live DB stats, zero hardcoded numbers)
- [x] SQL deliverables: `database/views.sql`, `database/procedures.sql`, `database/triggers.sql`, `database/sample_data.sql` (32 students, 6 depts, 15 skills, 7 companies, 9 jobs, real Spring Security BCrypt hashes verified), `database/reports.sql` (all 12 DBMS showcase queries)
- [x] `SampleDataBcryptVerificationTest` (`1/1` passing), `MysqlScriptExecutorTest` (`1/1` passing)

### Phase 8 – Hardening and Documentation
- [x] Full audit against specification & patch pass completed:
  - All 4 SQL views (`vw_placement_summary`, `vw_company_wise_selections`, `vw_department_wise_placements`, `vw_student_application_summary`) wired directly into live Officer Dashboard and Analytics pages
  - Interview **Reschedule** Bootstrap modal wired to `POST /officer/interviews/{scheduleId}/reschedule`
  - Quick **Shortlist / Reject** actions on `APPLIED` rows in `officer/applications/list.html`
  - Dynamic target-scope field toggling in `officer/announcements/list.html`
  - Locked company, graduation year, and eligibility fields visually (with hidden inputs for validation) when editing a drive that already has applications
  - Fixed `eligibleOnly` drive filtering in `StudentDriveController` to evaluate matching published drives **before** paginating
  - Added linked Interview Rounds (published results only) and Job Offer card to `student/applications/detail.html`
  - Wired reusable confirmation modal (`data-confirm-form`) to destructive actions (cancel drive, deactivate student, delete department, delete resume, withdraw application)
  - Expanded real-MySQL integration tests to cover role forgery via MockMvc, duplicate email/register no, academic verification reset, job lifecycle & invalid package range, full application/interview/offer workflow, UNIQUE & CHECK constraints, and all 4 views + stored procedure
- [x] Full compile of 114 main + 11 test Java files (`release 21`) with zero errors
- [x] Unit test suite: **20 run, 0 failed, 0 errors, 0 skipped**
- [x] Comprehensive `README.md` with Mermaid architecture & ER diagrams, normalization walkthrough, exact SQL run order, env vars, demo creds, SQL-to-feature map, testing guide, and known limitations

## Known Limitations & Environment Notes
1. **Isolated MariaDB 10.4.28 for live verification** — The machine's running `MySQL57` (5.7.44) service on port `3306` was left completely untouched (password-protected `root@localhost`, no env creds). Live SQL loading, integration tests, page render smoke tests, and the running preview server use an isolated temporary **MariaDB 10.4.28** instance on `127.0.0.1:3307` (which enforces `CHECK` constraints, triggers, views, stored procedures, transactions, and `RANK() OVER (...)` window functions via the MySQL wire protocol).
2. **Interactive Chrome visual click-through** — Chrome remote debugging was not enabled on this machine (`DevToolsActivePort` ENOENT), so visual browser verification could not be automated. Instead, `PageRenderSmokeTest` verified all **57 routes** (public, officer HTML, student HTML, analytics JSON APIs, CSV exports, and 403 boundary check) return HTTP 200/403 with zero Thymeleaf, SpEL, SQL, or lazy-loading errors. You can open `http://localhost:8080` directly in your browser to inspect interactively.
3. **Seeded resume binaries** — `sample_data.sql` populates `resumes` metadata rows without dummy PDF files on disk; upload a PDF through **Resume Management** to test live file download.

## Real Bugs Found & Fixed During Live Testing & Full Audit
1. **`MysqlScriptExecutor.java`** — Inline trailing `-- comments` after `;` prevented splitting two `INSERT` statements during programmatic test script execution. Fixed by stripping trailing line comments outside string literals.
2. **`spring.jpa.open-in-view`** — Setting `open-in-view=false` caused `LazyInitializationException` in Thymeleaf views reading lazy associations. Changed to `true` in `application.properties` and `application-test.properties`.
3. **Thymeleaf 3.1 `th:if` + `th:replace` precedence HTTP 500 crashes** — In 5 templates (`student/academics.html`, `officer/students/list.html`, `officer/students/detail.html`, `officer/interviews/list.html`, `student/applications/detail.html`), `th:replace` executed before `th:if` on the same element, causing `SpelEvaluationException` for newly registered students without academic records. Wrapped with `<th:block th:if="...">`.
4. **Missing `resumeId` on `POST /student/drives/{id}/apply` → HTTP 500** — Made `resumeId` optional in `StudentDriveController.apply` (redirects with clear flash error) and added `@ExceptionHandler(MissingServletRequestParameterException.class)` in `GlobalExceptionHandler` returning HTTP 400.
5. **Partial inline offer edit wiping dates** — Replaced the partial inline form in `officer/offers/list.html` with a pre-populated **Edit Offer** Bootstrap modal (`offeredPackage`, `joiningDate`, `offerExpiryDate`, `offerStatus`).
6. **Job drive lock & Tab 2 validation UX** — Disabled `requiredSkillIds` checkboxes and updated lock banner when `hasApplications == true` in `officer/jobs/form.html`; added field-level validation feedback to Tab 2 eligibility fields and `officer/students/form.html`.
7. **Expired drive counts & banners** — Filtered expired drives out of `StudentDashboardController` open/eligible counts, added `Expired` badge in `student/drives/list.html`, prioritized `deadlinePassed` alert in `student/drives/detail.html`, and added missing-resume reminders.
8. **One-command local launcher (`run-careerbridge.ps1`)** — Fixes manual run errors (`ERROR 1045` on password-protected `MySQL57` port `3306`, `mvn` not on PATH) by starting isolated MariaDB 10.4 on `127.0.0.1:3307`, setting `JAVA_HOME`/DB env vars, and invoking IntelliJ's bundled `mvn.cmd spring-boot:run`.

## Verification Log (2026-12-24)
- All 5 SQL scripts (`schema.sql` → `views.sql` → `procedures.sql` → `triggers.sql` → `sample_data.sql`) loaded cleanly into `careerbridge_db` on `127.0.0.1:3307` (**exit code 0**: 25 tables, 4 views, 4 triggers, 1 procedure, 33 users).
- Full test suite against live database (`mvn.cmd test` with `TEST_DB_URL=...:3307/careerbridge_test_db`):
  - `SchemaValidationSmokeTest`: 1 run, 0 failures (`ddl-auto=validate` passed on all 25 tables)
  - `AuthIntegrationTest`: 6 run, 0 failures
  - `DatabaseObjectsIntegrationTest`: 9 run, 0 failures (25 tables, UNIQUE, CHECK, FK RESTRICT, 4 triggers, 4 views, stored procedure)
  - `PageRenderSmokeTest`: 4 run, 0 failures (including newly registered student regression test)
  - `WorkflowIntegrationTest`: 7 run, 0 failures (including application notification check)
  - Unit tests (`SampleDataBcryptVerificationTest`, `ApplicationStatusTransitionValidatorTest`, `EligibilityServiceTest`, `FileStorageServiceTest`, `MysqlScriptExecutorTest`, `CsvExporterTest`): 20 run, 0 failures
  - **Total: Tests run: 47, Failures: 0, Errors: 0, Skipped: 0 — BUILD SUCCESS**.
- Live HTTP audits against `http://localhost:8080` (started via `.\run-careerbridge.ps1`, zero server errors/exceptions):
  - `LiveAudit.java`: **all checks passed** (45 officer routes incl. 6 JSON analytics + 4 CSV exports, 15 student routes, 7 role-isolation/ownership checks, `missingCsrf=0`).
  - `WorkflowHttpAudit.java`: **27/27 PASS** (full end-to-end flow including `OFFER_UPDATE_PRESERVES_EXPIRY`, unpublished/published interview results, live analytics & CSV updates, targeted announcement notifications, and exact 5 rows in `application_status_history`).
- Full evidence and issue table recorded in `AUDIT.md`.
