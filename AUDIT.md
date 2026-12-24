# CareerBridge – Stack Verification & Full Application Audit

Last updated: 2026-12-24

## 1. Stack Verification Evidence

CareerBridge is a genuine **Spring Boot 3.4.5** server-rendered application backed by **Spring MVC**, **Spring Data JPA / Hibernate 6**, **Spring Security 6**, **Thymeleaf + Layout Dialect**, and **MySQL-compatible relational storage** (`ddl-auto=validate`).

### 1.1 `pom.xml`
- Parent: `org.springframework.boot:spring-boot-starter-parent:3.4.5` (`java.version` = `21`)
- Starters & core dependencies:
  - `org.springframework.boot:spring-boot-starter-web`
  - `org.springframework.boot:spring-boot-starter-thymeleaf`
  - `nz.net.ultraq.thymeleaf:thymeleaf-layout-dialect:3.4.0`
  - `org.thymeleaf.extras:thymeleaf-extras-springsecurity6`
  - `org.springframework.boot:spring-boot-starter-data-jpa`
  - `org.springframework.boot:spring-boot-starter-security`
  - `org.springframework.boot:spring-boot-starter-validation`
  - `com.mysql:mysql-connector-j` (`runtime`)
  - `org.springframework.boot:spring-boot-starter-test` (`test`)
  - `org.springframework.security:spring-security-test` (`test`)
- Build plugin: `org.springframework.boot:spring-boot-maven-plugin`

### 1.2 Entry Point & Component Examples
- `@SpringBootApplication` (+ `@EnableScheduling`): `src/main/java/com/careerbridge/CareerBridgeApplication.java`
- `@Controller`: `src/main/java/com/careerbridge/controller/StudentDriveController.java` (`@RequestMapping("/student/drives")`)
- `@Service` + `@Transactional`: `src/main/java/com/careerbridge/service/ApplicationService.java` (`submitApplication(...)`, `changeStatus(...)`)
- `JpaRepository`: `src/main/java/com/careerbridge/repository/ApplicationRepository.java` (extends `JpaRepository<Application, Long>, JpaSpecificationExecutor<Application>`)
- Spring Security Config: `src/main/java/com/careerbridge/config/SecurityConfig.java` (`BCryptPasswordEncoder`, form login, CSRF enabled by default, `migrateSession()`, role rules `/student/**` → `STUDENT`, `/officer/**` → `PLACEMENT_OFFICER`, `/resumes/**` → either)

### 1.3 Live `mvn spring-boot:run` Startup Log (via `run-careerbridge.ps1`)
```text
 :: Spring Boot ::                (v3.4.5)

Starting CareerBridgeApplication using Java 21.0.10 with PID 8292 (C:\Users\91934\Downloads\learning\projects\CareerBridge\target\classes started by 91934 in C:\Users\91934\Downloads\learning\projects\CareerBridge)
No active profile set, falling back to 1 default profile: "default"
Bootstrapping Spring Data JPA repositories in DEFAULT mode.
Finished Spring Data repository scanning in 214 ms. Found 21 JPA repository interfaces.
Tomcat initialized with port 8080 (http)
Starting Servlet engine: [Apache Tomcat/10.1.40]
HHH000412: Hibernate ORM core version 6.6.13.Final
HikariPool-1 - Starting...
HikariPool-1 - Added connection com.mysql.cj.jdbc.ConnectionImpl@570ed9c
HikariPool-1 - Start completed.
Initialized JPA EntityManagerFactory for persistence unit 'default'
Global AuthenticationManager configured with UserDetailsService bean with name customUserDetailsService
Tomcat started on port 8080 (http) with context path '/'
Started CareerBridgeApplication in 12.987 seconds (process running for 13.71)
```

---

## 2. Why Manual Running Produced Errors

1. **Port `3306` MySQL password mismatch**: `application.properties` defaults `DB_URL` to `jdbc:mysql://localhost:3306/careerbridge_db` with empty password. The machine's Windows service `MySQL57` (MySQL 5.7.44) listens on port `3306` and rejects passwordless `root@localhost` (`ERROR 1045 (28000)`). That service was left untouched.
2. **`mvn` not on system PATH**: Maven 3 is bundled inside IntelliJ (`C:\Program Files\JetBrains\IntelliJ IDEA 2025.3.3\plugins\maven\lib\maven3\bin\mvn.cmd`) and Java 21 is bundled as JetBrains Runtime (`C:\Program Files\JetBrains\IntelliJ IDEA 2025.3.3\jbr`).
3. **Fix**: Added [`run-careerbridge.ps1`](run-careerbridge.ps1) at the project root. It starts the isolated MariaDB 10.4.28 instance on `127.0.0.1:3307` (if not already listening), configures `JAVA_HOME`, `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD`, and launches `mvn.cmd spring-boot:run`.

---

## 3. Student "Apply" Verification & Root Causes Checked

Tested against `http://localhost:8080` across multiple student personas:

| Account | Scenario | Result |
|---|---|---|
| `ananya.sharma@college.edu` | Drive #3 (verified, eligible, has resume) | HTTP 200, Apply form shown with CSRF token, submits cleanly |
| `ananya.sharma@college.edu` | `POST /student/drives/3/apply` with missing `resumeId` | **Was HTTP 500** (`MissingServletRequestParameterException`); **now HTTP 302** redirect to `/student/drives/3` with clear flash error |
| `rohan.verma@college.edu` | Drive #1 (verified, eligible, has resume) | HTTP 200, Apply form shown with `Rohan_Verma_Resume.pdf` |
| `rohan.verma@college.edu` | Drive #7 (expired deadline) | HTTP 200, no Apply form, alert: *"Applications closed: You cannot apply because the application deadline has passed."* |
| `rohan.verma@college.edu` | Drive #8 (`DRAFT`) | HTTP 400 friendly error page |
| `vikram.desai@college.edu` | Drive #1 (CGPA/backlog ineligible) | HTTP 200, no Apply form, specific failure reasons + missing-resume reminder |
| `meera.iyer@college.edu` | Drive #3 (unverified record, no resume) | HTTP 200, no Apply form, clear unverified alert + missing-resume reminder |
| `sneha.patel@college.edu` | Drive #3 (IT, 7.95 CGPA, 0 backlogs, has resume) | HTTP 200, Apply form shown |
| `arjun.menon@college.edu` | Drive #3 (IT, 6.45 CGPA, 0 backlogs, no resume) | HTTP 200, no Apply form, clear ineligibility + missing-resume reminder |
| `inactive.user@college.edu` | Login | HTTP 302 redirect to `/auth/inactive` |

---

## 4. Issues Found & Fixed

| Page / Feature | Symptom | Root Cause | Fix | Test / Verification | Status |
|---|---|---|---|---|---|
| `student/academics.html`, `officer/students/list.html`, `officer/students/detail.html`, `officer/interviews/list.html`, `student/applications/detail.html` | **HTTP 500** `SpelEvaluationException` when newly registered student has no academic record or nullable nested relation | In Thymeleaf 3.1, `th:replace` evaluates **before** `th:if` on the same HTML element | Wrapped each conditional fragment with `<th:block th:if="...">` | `PageRenderSmokeTest.newlyRegisteredStudentWithNoAcademicRecordRendersCleanlyAndMissingResumeRedirects` + `WorkflowHttpAudit` | Fixed & Verified |
| `StudentDriveController.apply` + `GlobalExceptionHandler` | **HTTP 500** if `POST /student/drives/{id}/apply` omits `resumeId` | Required `@RequestParam Long resumeId` threw `MissingServletRequestParameterException` with no handler | Made `resumeId` optional and redirected with flash error; added `@ExceptionHandler(MissingServletRequestParameterException.class)` returning HTTP 400 | `PageRenderSmokeTest` + `LiveAudit` (`302` instead of `500`) | Fixed & Verified |
| `officer/offers/list.html` | Editing an offer's package/status silently cleared `joiningDate` and `offerExpiryDate` to `NULL` | Inline table form omitted `joiningDate` and `offerExpiryDate` inputs | Replaced inline form with an **Edit Offer** Bootstrap modal pre-populated with `offeredPackage`, `joiningDate`, `offerExpiryDate`, and `offerStatus` | `WorkflowHttpAudit` (`OFFER_UPDATE_PRESERVES_EXPIRY`: `before=true after=true`) | Fixed & Verified |
| `officer/jobs/form.html` | Required-skill checkboxes appeared editable when locked (`hasApplications == true`), and Tab 2 lacked validation styling | Missing `disabled` state / lock notice for `requiredSkillIds` and missing `is-invalid`/`invalid-feedback` on eligibility fields | Updated lock banner, disabled `requiredSkillIds` when locked, added global error banner + per-field validation feedback on Tab 2 | `LiveAudit` (`lockedBanner=true`, `skillCheckboxes=15`) + `mvn test` | Fixed & Verified |
| `officer/students/form.html` | Validation errors on `dateOfBirth`, `password`, and `address` were not highlighted | Missing `is-invalid` / `invalid-feedback` bindings | Added field-level Bootstrap validation markup | Template compile & `PageRenderSmokeTest` | Fixed & Verified |
| `StudentDashboardController`, `StudentDriveController`, `student/drives/list.html`, `student/drives/detail.html` | Expired published drives counted as open/eligible and displayed misleading green eligibility banner | Deadline check missing from dashboard counts and list badge; banner order put `eligible` before `deadlinePassed` | Filtered expired drives out of dashboard counts, added `now` model attribute, showed `Expired` badge in list, prioritized `deadlinePassed` alert in detail, added missing-resume reminder | `LiveAudit` + `PageRenderSmokeTest` | Fixed & Verified |
| Local run failure (`ERROR 1045`) | Running `mvn spring-boot:run` directly failed to connect to MySQL | Default `DB_URL` pointed at password-protected `MySQL57` on port `3306`; `mvn` not on PATH | Added `run-careerbridge.ps1` using IntelliJ JBR 21, bundled Maven 3, and isolated MariaDB 10.4 on port `3307` | Live startup verified on `http://localhost:8080` | Fixed & Verified |
| `WorkflowIntegrationTest` | Did not assert notification row created on application submit | Missing `NotificationRepository` assertion | Added unread notification increment assertion | `mvn test` (`WorkflowIntegrationTest`: 7/7) | Fixed & Verified |

---

## 5. Verification Summary

### 5.1 Automated Maven Test Suite (`mvn.cmd test` against `127.0.0.1:3307/careerbridge_test_db`)
- `AuthIntegrationTest`: 6 run, 0 failed
- `DatabaseObjectsIntegrationTest`: 9 run, 0 failed (25 tables, UNIQUE/CHECK/FK RESTRICT, 4 triggers, 4 views, stored procedure)
- `PageRenderSmokeTest`: 4 run, 0 failed (including newly registered student regression test)
- `WorkflowIntegrationTest`: 7 run, 0 failed (including notification creation check)
- `SchemaValidationSmokeTest`: 1 run, 0 failed (`ddl-auto=validate`)
- Unit tests (`SampleDataBcryptVerificationTest` 1, `ApplicationStatusTransitionValidatorTest` 3, `EligibilityServiceTest` 10, `FileStorageServiceTest` 4, `MysqlScriptExecutorTest` 1, `CsvExporterTest` 1): 20 run, 0 failed
- **Final result**: `Tests run: 47, Failures: 0, Errors: 0, Skipped: 0 — BUILD SUCCESS`

### 5.2 Live HTTP Audits (against running `http://localhost:8080`)
- **`LiveAudit.java`**: **All checks passed** — 45 Officer routes (HTML + 6 JSON analytics APIs + 4 CSV exports), 15 Student routes, 7 role-isolation/ownership checks (`403`/`404`/`400`), pagination checks, `missingCsrf=0` on every 200 HTML response.
- **`WorkflowHttpAudit.java`**: **27/27 PASS** — register → save academics → upload PDF → download PDF → officer find & verify → create company → create & publish drive → student sees eligible Apply form → apply → duplicate apply rejected → shortlist → add round → schedule interview → unpublished result hidden → published result visible → mark selected → release offer → Edit Offer modal preserves `joiningDate`/`offerExpiryDate` → student accepts → live analytics JSON reflects new company → CSV reflects new offer → targeted announcement broadcast → student receives notification → mark-all-read → **exact 5 rows** in `application_status_history` (`NULL→APPLIED` by student, then 4 transitions by officer).
- **Server log during both audits**: zero exceptions, zero stack traces, zero `DefaultHandlerExceptionResolver` warnings.
- Database `careerbridge_db` was cleanly reloaded from `schema.sql` → `views.sql` → `procedures.sql` → `triggers.sql` → `sample_data.sql` after the E2E audit so the running app has spotless seed data (25 tables, 4 views, 4 triggers, 1 procedure, 33 users).

### 5.3 Not Verified / Limitations
1. **Interactive Chrome visual click-through**: Chrome remote debugging (`DevToolsActivePort`) is not enabled on this machine, so automated browser clicking/screenshots could not run. Verification was performed via real HTTP requests (`HttpClient`) and Spring `MockMvc` rendering.
2. **MySQL 8.0 vs MariaDB 10.4.28**: The local `MySQL57` (5.7.44) service on port `3306` rejects passwordless root and does not enforce `CHECK` constraints, so live tests run against isolated **MariaDB 10.4.28** on `127.0.0.1:3307` (which enforces `CHECK`, triggers, views, stored procedures, and window functions via MySQL wire protocol).
3. **Direct API partial update on `OfferService.updateOffer`**: The UI Edit Offer modal always submits existing `joiningDate`/`offerExpiryDate` values so dates are preserved cleanly, while a direct raw HTTP POST that omits those parameters altogether still passes `null` to `OfferService.updateOffer`.

---

## 6. How to Start & Demo Logins

### Start the App (PowerShell)
```powershell
cd c:\Users\91934\Downloads\learning\projects\CareerBridge
.\run-careerbridge.ps1
```
Open **http://localhost:8080** in your browser.

### Development-Only Demo Credentials (`database/sample_data.sql`)
- **Placement Officer**: `officer@careerbridge.edu` / `Officer@123`
- **Student (verified, 2 offers)**: `ananya.sharma@college.edu` / `Student@123`
- **Student (verified, eligible on Drive #1)**: `rohan.verma@college.edu` / `Student@123`
- **Student (unverified)**: `meera.iyer@college.edu` / `Student@123`
- **Inactive student (blocked login)**: `inactive.user@college.edu` / `Student@123`
