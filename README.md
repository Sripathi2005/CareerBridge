# CareerBridge — College Placement and Recruitment Management System

[![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.5-6DB33F?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![MySQL](https://img.shields.io/badge/MySQL-8.0%2B-4479A1?logo=mysql&logoColor=white)](https://www.mysql.com/)
[![Thymeleaf](https://img.shields.io/badge/Thymeleaf-3.x-005F0F?logo=thymeleaf&logoColor=white)](https://www.thymeleaf.org/)
[![Bootstrap](https://img.shields.io/badge/Bootstrap-5.3-7952B3?logo=bootstrap&logoColor=white)](https://getbootstrap.com/)
[![Tests](https://img.shields.io/badge/Tests-47%2F47%20Passing-brightgreen)](#10-testing--verification)

**CareerBridge** is an individual B.Tech Computer Science **DBMS capstone project** — a full-stack, server-rendered **College Placement and Recruitment Management System** built with **Java 21, Spring Boot 3.4.5, Spring MVC, Spring Data JPA/Hibernate 6, Spring Security 6, Thymeleaf, Bootstrap 5, Chart.js, and MySQL 8**.

Its centerpiece is **relational database engineering**: **25 normalized tables (3NF)**, SQL-first schema (`ddl-auto=validate`), `CHECK` constraints, `UNIQUE` and `ON DELETE RESTRICT/CASCADE` integrity, **4 SQL views**, **1 stored procedure**, **4 defense-in-depth triggers**, and a **12-query DBMS showcase (`database/reports.sql`)**.

---

## Table of Contents

1. [Problem Statement & Objectives](#1-problem-statement--objectives)
2. [Roles & End-to-End Workflow](#2-roles--end-to-end-workflow)
3. [Features](#3-features)
4. [Tech Stack & Architecture](#4-tech-stack--architecture)
5. [Project Structure](#5-project-structure)
6. [Database Design & Setup](#6-database-design--setup)
7. [SQL Concept-to-Feature Map](#7-sql-concept-to-feature-map)
8. [Configuration & Environment Variables](#8-configuration--environment-variables)
9. [Running the Application](#9-running-the-application)
10. [Testing & Verification](#10-testing--verification)
11. [Demo Credentials (Development Only)](#11-demo-credentials-development-only)
12. [Known Limitations](#12-known-limitations)

---

## 1. Problem Statement & Objectives

Campus placement cells often manage student eligibility, company drives, interview schedules, and offers across disconnected spreadsheets and emails. This leads to duplicate records, manual eligibility errors, missing audit trails, and unreliable placement reports.

**Objectives:**
- Centralize the placement lifecycle on a single 3NF MySQL relational database.
- Enforce **strictly two roles**: `STUDENT` and `PLACEMENT_OFFICER` (no recruiter/company login exists anywhere — companies are managed as database records by the officer).
- Evaluate eligibility dynamically from database rules (`CGPA`, active/history backlogs, 10th/12th %, department, graduation year, verification status) with specific failure reasons.
- Preserve complete auditability through eligibility snapshots at apply time, trigger-populated academic audit history, and service-layer application status history.
- Power live analytics dashboards and CSV exports from real SQL views, native queries, and a stored procedure.

---

## 2. Roles & End-to-End Workflow

```text
Student Registration → Academic Record Verification → Company Management
→ Job Drive Posting (+ Eligibility Criteria & Required Skills)
→ Eligibility Check → Transactional Application (+ Eligibility Snapshot)
→ Shortlisting → Interview Rounds & Scheduling → Result Recording & Publishing
→ Selection → Offer Release → Student Accept / Decline / Auto-Expiry
→ Live Analytics (Chart.js + Stored Procedure + Views) & CSV Exports
```

---

## 3. Features

### Student Portal (`/student/**`)
- **Dashboard**: Live profile completion %, open (non-expired) drives, eligible drives, submitted applications, upcoming interviews, application status breakdown, recent announcements, and notifications.
- **My Profile & Academic Details**: Personal details editing; academic record submission/update (automatically resets `is_verified` to `FALSE` until re-verified by an officer).
- **Skills & Certifications**: Manage skills with proficiency (`BEGINNER`, `INTERMEDIATE`, `ADVANCED`) and certifications with optional credential URLs.
- **Resume Management**: Upload multiple PDF/DOC/DOCX resumes (max 2 MB, UUID filename, extension + content-type + `%PDF-` magic-byte check, path-traversal protection), set a primary resume, and securely download own resumes.
- **Placement Drives**: Browse/search published drives, filter by department or **Eligible only** (evaluated before pagination), view detailed eligibility check results (all failed reasons listed), and apply with a selected resume.
- **My Applications**: Track status transitions, view audit history, linked published interview rounds, linked job offers, and withdraw eligible applications (`APPLIED` or `SHORTLISTED` before deadline).
- **Interview Schedule**: View scheduled rounds, mode (`ONLINE`/`OFFLINE`), venue/link, and results (**only when published** by the officer).
- **My Offers**: View released offers (supports multiple offers across different drives) and accept/decline while `PENDING` and unexpired.
- **Notifications**: Real-time unread count in top bar, mark as read, mark all read.

### Placement Officer Portal (`/officer/**`)
- **Dashboard**: Live KPIs from `vw_placement_summary`, department-wise placement stats (`vw_department_wise_placements`), company-wise selections (`vw_company_wise_selections`), and recent status-history activity.
- **Student Management**: Add, edit, search (name/register number), filter (department/year), activate/deactivate accounts, and verify/revoke academic records.
- **Department Management**: Full CRUD loaded dynamically from MySQL with student counts (deletion blocked if students belong to the department).
- **Company Management**: Add, edit, search, and view company profile pages listing all posted drives.
- **Job Drive Management**: Tabbed create/edit form (**Drive Details**, **Eligibility Criteria**, **Required Skills**), `DRAFT` / `PUBLISHED` / `CLOSED` / `CANCELLED` lifecycle, criteria & required-skills lock once applications exist, eligible/ineligible student breakdown per drive, and `JOB_PUBLISHED` notifications on publish.
- **Application Management**: Filter by company/job/status, quick **Shortlist / Reject** actions, and centralized status transitions via `ApplicationService.changeStatus(...)` enforcing the state machine (`APPLIED → SHORTLISTED → IN_PROCESS → SELECTED → OFFERED`, plus `NOT_SELECTED`/`WITHDRAWN`).
- **Interview Management**: Define custom round counts per job, schedule interviews (automatically moving `SHORTLISTED → IN_PROCESS`), reschedule via modal, record results/feedback, and toggle publish visibility.
- **Offer Management**: Release offers strictly for `SELECTED` applications (automatically transitioning to `OFFERED`), edit package/dates/status via pre-populated modal, and automatic hourly + lazy-read expiry of overdue `PENDING` offers.
- **Announcements & Notifications**: Broadcast to `ALL`, `DEPARTMENTS`, `YEARS`, or `DEPARTMENTS_AND_YEARS` using normalized mapping tables with automatic notification fan-out.
- **Reports & Analytics**: Chart.js dashboards powered by JSON endpoints querying real MySQL views/queries, `CALL sp_generate_placement_statistics(year)` output table, top student summary (`vw_student_application_summary`), and **RFC 4180 CSV exports** for `students`, `applications`, `placements`, and `offers`.

---

## 4. Tech Stack & Architecture

- **Backend**: Java 21, Spring Boot `3.4.5`, Spring MVC, Spring Data JPA / Hibernate `6.6.13`, Spring Security 6, Bean Validation, Maven
- **Frontend**: Thymeleaf + Thymeleaf Layout Dialect `3.4.0`, HTML5, CSS3, JavaScript, Bootstrap `5.3`, Bootstrap Icons, Chart.js `4.4`
- **Database**: MySQL `8.0.16+` (InnoDB, `utf8mb4`, `mysql-connector-j`, `ddl-auto=validate`)
- **Testing**: JUnit 5, Spring Boot Test, Spring Security Test, MockMvc, real MySQL-compatible test DB (`careerbridge_test_db`)

```mermaid
flowchart LR
    Browser["Browser (Bootstrap 5 + Chart.js)"] -->|HTML / Forms / CSRF| Controller["Controllers (MVC + Analytics JSON / CSV)"]
    Controller --> Security["Spring Security 6 + Ownership Checks"]
    Controller --> Service["Services (@Transactional Business Logic)"]
    Service --> Repo["Spring Data JPA Repositories (21)"]
    Service --> Storage["FileStorageService (uploads/resumes/)"]
    Repo --> MySQL[("MySQL 8 (25 Tables, 4 Views, 1 Procedure, 4 Triggers)")]
    Service -->|Native SQL / CALL sp_*| MySQL
```

**Architecture layers** (`com.careerbridge`): `config`, `controller`, `service`, `repository`, `entity`, `dto`, `security`, `exception`, `util`.
No Lombok is used — explicit getters/setters keep every class easy to read and explain in a viva.

---

## 5. Project Structure

```text
CareerBridge/
├── database/
│   ├── schema.sql          # Single source of truth DDL (25 tables, PK/FK/UNIQUE/CHECK, 6 indexes)
│   ├── views.sql           # 4 analytical SQL views
│   ├── procedures.sql      # sp_generate_placement_statistics(IN p_graduation_year INT)
│   ├── triggers.sql        # 4 defense-in-depth triggers
│   ├── sample_data.sql     # Development seed data (6 depts, 32 students, 7 companies, 9 drives, etc.)
│   └── reports.sql         # 12 DBMS showcase queries (joins, subqueries, window functions, EXPLAIN, txns)
├── src/
│   ├── main/
│   │   ├── java/com/careerbridge/
│   │   │   ├── CareerBridgeApplication.java
│   │   │   ├── config/         # SecurityConfig, OfficerBootstrapRunner, etc.
│   │   │   ├── controller/     # Auth, Student, Officer, Analytics, ResumeDownload controllers
│   │   │   ├── dto/            # Form & view DTOs with Bean Validation
│   │   │   ├── entity/         # 25-table JPA entities + 13 enums
│   │   │   ├── exception/      # GlobalExceptionHandler + custom exceptions
│   │   │   ├── repository/     # 21 Spring Data JPA repositories
│   │   │   ├── security/       # CustomUserDetails, auth handlers, SecurityContextHelper
│   │   │   ├── service/        # EligibilityService, ApplicationService, Interview/Offer/Analytics services
│   │   │   └── util/           # CsvExporter, ApplicationStatusTransitionValidator
│   │   └── resources/
│   │       ├── application.properties
│   │       ├── static/         # CSS & JS
│   │       └── templates/      # Thymeleaf layouts, reusable fragments, auth/student/officer/error pages
│   └── test/                   # Unit tests + real-DB integration & MockMvc smoke tests (47 tests)
├── AUDIT.md                    # Stack verification, Student Apply check, full audit & fix table
├── PROGRESS.md                 # Phase-by-phase build log & verification results
├── CareerBridge_Capstone_Presentation.pptx
├── pom.xml
├── run-careerbridge.ps1        # Local Windows launcher helper
└── README.md
```

---

## 6. Database Design & Setup

### Exact SQL Run Order
Create `careerbridge_db` and `careerbridge_test_db`, then execute in this exact order using the `mysql` CLI or MySQL Workbench (`procedures.sql` and `triggers.sql` use `DELIMITER` blocks):

1. `database/schema.sql` — 25 tables, constraints, and 6 indexes
2. `database/views.sql` — 4 SQL views
3. `database/procedures.sql` — `sp_generate_placement_statistics`
4. `database/triggers.sql` — 4 triggers
5. `database/sample_data.sql` — realistic Indian college development seed data

```bash
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS careerbridge_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci; CREATE DATABASE IF NOT EXISTS careerbridge_test_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
mysql -u root -p careerbridge_db < database/schema.sql
mysql -u root -p careerbridge_db < database/views.sql
mysql -u root -p careerbridge_db < database/procedures.sql
mysql -u root -p careerbridge_db < database/triggers.sql
mysql -u root -p careerbridge_db < database/sample_data.sql
```

*(Run `database/reports.sql` separately in Workbench or CLI to demonstrate the 12 standalone SQL concepts.)*

### 25 Tables by Domain

| Domain | Tables |
|---|---|
| **Identity** | `roles`, `users`, `departments` |
| **Student** | `students`, `academic_records`, `academic_record_audit`, `skills`, `student_skills`, `certifications`, `resumes` |
| **Company & Jobs** | `companies`, `job_postings`, `job_eligibility`, `eligible_departments`, `job_required_skills` |
| **Applications** | `applications`, `application_status_history` |
| **Interviews** | `interview_rounds`, `interview_schedules`, `interview_results` |
| **Offers** | `offers` |
| **Communication** | `announcements`, `announcement_departments`, `announcement_years`, `notifications` |

**Key indexes**: `students(department_id, graduation_year)`, `applications(job_id, application_status)`, `applications(student_id)`, `job_postings(status, application_deadline)`, `notifications(user_id, is_read)`, `interview_schedules(scheduled_at)`.

### ER Diagram

```mermaid
erDiagram
    roles ||--o{ users : assigns
    departments ||--o{ students : contains
    users ||--|| students : profile
    students ||--|| academic_records : has
    users ||--o{ academic_records : verifies
    students ||--o{ academic_record_audit : audited
    students ||--o{ student_skills : has
    skills ||--o{ student_skills : tagged
    students ||--o{ certifications : earns
    students ||--o{ resumes : uploads
    companies ||--o{ job_postings : posts
    users ||--o{ job_postings : creates
    job_postings ||--|| job_eligibility : requires
    job_postings ||--o{ eligible_departments : allows
    departments ||--o{ eligible_departments : listed
    job_postings ||--o{ job_required_skills : seeks
    skills ||--o{ job_required_skills : listed
    students ||--o{ applications : submits
    job_postings ||--o{ applications : receives
    resumes ||--o{ applications : attached
    applications ||--o{ application_status_history : tracks
    users ||--o{ application_status_history : changes
    job_postings ||--o{ interview_rounds : defines
    applications ||--o{ interview_schedules : scheduled
    interview_rounds ||--o{ interview_schedules : round
    interview_schedules ||--|| interview_results : evaluates
    applications ||--|| offers : receives
    users ||--o{ announcements : publishes
    announcements ||--o{ announcement_departments : targets
    departments ||--o{ announcement_departments : targeted
    announcements ||--o{ announcement_years : targets
    users ||--o{ notifications : receives
```

### Normalization (1NF / 2NF / 3NF)
- **1NF (Atomic values)**: No comma-separated multi-values anywhere. Skills live in `student_skills` and `job_required_skills`, eligible departments in `eligible_departments`, and announcement targets in `announcement_departments` / `announcement_years`.
- **2NF (No partial dependencies)**: Composite-PK tables store only attributes dependent on the whole key (e.g., `proficiency` depends on `(student_id, skill_id)`).
- **3NF (No transitive dependencies)**: Lookup names live exclusively in normalized tables (`departments`, `companies`, `roles`, `skills`) referenced via foreign keys.

### Foreign Key Policy & Why Status History Is in Java
- Business records (including `application_status_history`) use **`ON DELETE RESTRICT`** so historical recruitment data cannot be wiped; users/students are deactivated instead of deleted.
- Pure child/mapping tables (`job_eligibility`, `eligible_departments`, `job_required_skills`, `announcement_departments`, `announcement_years`, `student_skills`) use **`ON DELETE CASCADE`**.
- `application_status_history` is written **exclusively by `ApplicationService.changeStatus(...)`** — never by a trigger — because a MySQL trigger cannot know the authenticated `changed_by` user from Spring Security. Triggers handle pure DB invariants instead.

---

## 7. SQL Concept-to-Feature Map

| SQL Concept | Defined In | Used In Application |
|---|---|---|
| `CHECK` constraints & VARCHAR statuses | `database/schema.sql` | Validated by JPA `@Enumerated(EnumType.STRING)` |
| `UNIQUE(student_id, job_id)` | `database/schema.sql` | Duplicate application protection in `ApplicationService` |
| `vw_placement_summary` | `database/views.sql` | Officer Dashboard KPIs & `/officer/analytics` summary |
| `vw_company_wise_selections` | `database/views.sql` | Officer Dashboard & `/officer/analytics/api/company-selections` |
| `vw_department_wise_placements` | `database/views.sql` | Officer Dashboard & `/officer/analytics/api/department-placements` |
| `vw_student_application_summary` | `database/views.sql` | Top Student Placement Summary table on `/officer/analytics` |
| `sp_generate_placement_statistics` | `database/procedures.sql` | `AnalyticsService.callPlacementStatisticsProcedure(...)` on `/officer/analytics` |
| `trg_academic_records_after_update` | `database/triggers.sql` | Academic Audit Trail table on Student & Officer views |
| `trg_applications_before_insert`, `trg_offers_before_insert`, `trg_interview_schedules_before_insert` | `database/triggers.sql` | Defense-in-depth guards tested in `DatabaseObjectsIntegrationTest` |
| `INNER JOIN`, `LEFT JOIN`, 4+ table joins, scalar/correlated subqueries, `EXISTS`/`NOT EXISTS`, `GROUP BY ... HAVING`, aggregates, `RANK() OVER (...)`, `EXPLAIN`, `START TRANSACTION / SAVEPOINT / ROLLBACK / COMMIT` | `database/reports.sql` | Analytics queries & DBMS viva showcase |

---

## 8. Configuration & Environment Variables

No real secrets are committed. Override defaults via environment variables:

| Variable | Default | Purpose |
|---|---|---|
| `DB_URL` | `jdbc:mysql://localhost:3306/careerbridge_db?...` | MySQL JDBC connection URL |
| `DB_USERNAME` | `root` | Database username |
| `DB_PASSWORD` | *(empty)* | Database password |
| `TEST_DB_URL` | `jdbc:mysql://localhost:3306/careerbridge_test_db?...` | Real MySQL test database URL |
| `TEST_DB_USERNAME` | `root` | Test DB username |
| `TEST_DB_PASSWORD` | *(empty)* | Test DB password |
| `CAREERBRIDGE_ADMIN_EMAIL` | *(empty)* | Optional first-run officer bootstrap email |
| `CAREERBRIDGE_ADMIN_PASSWORD` | *(empty)* | Optional first-run officer bootstrap password |
| `UPLOAD_DIR` | `uploads/resumes` | Directory for uploaded resumes (git-ignored) |
| `MAX_RESUME_BYTES` | `2097152` | Max resume upload size (2 MB) |
| `SERVER_PORT` | `8080` | HTTP server port |

**Officer Bootstrap**: If no `PLACEMENT_OFFICER` exists on startup and both `CAREERBRIDGE_ADMIN_EMAIL` and `CAREERBRIDGE_ADMIN_PASSWORD` are set, `OfficerBootstrapRunner` creates one automatically using BCrypt. No production password is ever hardcoded.

---

## 9. Running the Application

### Prerequisites
- **Java 21**
- **Maven 3.x**
- **MySQL 8.0.16+** (or MariaDB 10.4+ for local development)

### Standard Run
```bash
# 1. Initialize database using the 5 SQL scripts in Section 6
# 2. Configure DB credentials (if not root with empty password)
export DB_URL="jdbc:mysql://localhost:3306/careerbridge_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata&characterEncoding=UTF-8"
export DB_USERNAME="root"
export DB_PASSWORD="your_password"

# 3. Start CareerBridge
mvn spring-boot:run
```
Open **http://localhost:8080**.

*(On Windows PowerShell in this dev setup, [`run-careerbridge.ps1`](run-careerbridge.ps1) launches the isolated MariaDB 10.4 instance on port `3307` and runs IntelliJ's bundled Maven + Java 21.)*

---

## 10. Testing & Verification

### Unit Tests (no database required)
```bash
mvn test -DexcludedGroups=integration
```

### Full Suite (including real-DB integration & MockMvc tests)
```bash
mvn test
```

### Verified Results (2026-12-24)
Tested against `careerbridge_test_db` and live `http://localhost:8080` (see [AUDIT.md](AUDIT.md) and [PROGRESS.md](PROGRESS.md) for complete logs and issue-fix table):

- **Maven Test Suite**: **`Tests run: 47, Failures: 0, Errors: 0, Skipped: 0 — BUILD SUCCESS`**
  - `AuthIntegrationTest` (6), `DatabaseObjectsIntegrationTest` (9), `PageRenderSmokeTest` (4), `WorkflowIntegrationTest` (7), `SchemaValidationSmokeTest` (1), plus 20 unit tests (`EligibilityServiceTest` 10, `FileStorageServiceTest` 4, `ApplicationStatusTransitionValidatorTest` 3, `SampleDataBcryptVerificationTest` 1, `MysqlScriptExecutorTest` 1, `CsvExporterTest` 1).
- **Live HTTP Route & Security Audit**: All 45 officer routes (HTML, 6 JSON analytics APIs, 4 CSV exports), 15 student routes, and 7 role-isolation/ownership checks passed with zero missing CSRF tokens (`missingCsrf=0`).
- **End-to-End HTTP Workflow Audit**: **27/27 PASS** covering registration → academics → PDF upload/download → officer verify → company → drive publish → apply → duplicate rejection → shortlist → round & schedule → unpublished result hidden / published visible → select → offer release & edit preserving dates → accept → live analytics & CSV updates → targeted announcement fan-out → mark-all-read → exact **5** rows in `application_status_history`.

---

## 11. Demo Credentials (Development Only)

> **WARNING**: Seeded in `database/sample_data.sql` for local development and viva demos only. Never use in production.

| Role | Email | Password | Notes |
|---|---|---|---|
| Placement Officer | `officer@careerbridge.edu` | `Officer@123` | Full officer dashboard & analytics |
| Student (CSE, verified) | `ananya.sharma@college.edu` | `Student@123` | Holds 2 offers (`ACCEPTED` + `PENDING`) |
| Student (IT, verified) | `rohan.verma@college.edu` | `Student@123` | Eligible on Drive #1, declined offer + upcoming interview |
| Student (CSE, unverified) | `meera.iyer@college.edu` | `Student@123` | Demonstrates unverified apply block |
| Student (`INACTIVE`) | `inactive.user@college.edu` | `Student@123` | Demonstrates blocked inactive login |

---

## 12. Known Limitations

- **Local DB version during audit**: On the development machine, Windows service `MySQL57` (`5.7.44`) on port `3306` rejects passwordless root and does not enforce `CHECK` constraints, so live testing ran against an isolated **MariaDB `10.4.28`** instance on `127.0.0.1:3307` (supporting `CHECK`, triggers, views, stored procedures, and window functions via MySQL wire protocol). All DDL targets **MySQL `8.0.16+`**.
- **Browser automation**: Automated Chrome click-through was unavailable (`DevToolsActivePort` disabled); end-to-end verification was executed via live `HttpClient` requests and Spring `MockMvc`.
- **Declined/expired offers**: Leaving an offer `DECLINED` or `EXPIRED` intentionally keeps its parent application in `OFFERED` status.
- **Seeded resume binaries**: `sample_data.sql` populates `resumes` metadata rows without pre-generated PDF files on disk; upload a real PDF via **Resume Management** to test file downloads.
- **Raw partial POST to `/officer/offers/{id}/update`**: The UI Edit Offer modal pre-populates existing `joiningDate`/`offerExpiryDate` values so dates are preserved; a raw HTTP POST omitting those parameters passes `null` to `OfferService.updateOffer(...)`.
