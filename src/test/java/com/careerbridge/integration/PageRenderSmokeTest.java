package com.careerbridge.integration;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.mock.web.MockHttpSession;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Renders every Officer, Student, and Analytics endpoint end-to-end against real
 * careerbridge_test_db to catch any Thymeleaf/SpEL/SQL/JSON error.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Tag("integration")
class PageRenderSmokeTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void allPublicPagesRender() throws Exception {
        mockMvc.perform(get("/auth/login")).andExpect(status().isOk());
        mockMvc.perform(get("/auth/register")).andExpect(status().isOk());
        mockMvc.perform(get("/auth/access-denied")).andExpect(status().isOk());
        mockMvc.perform(get("/auth/inactive")).andExpect(status().isOk());
    }

    @Test
    void allOfficerPagesJsonApisAndCsvExportsRender() throws Exception {
        MvcResult login = mockMvc.perform(formLogin("/auth/login")
                        .user("email", "officer@careerbridge.edu")
                        .password("password", "Officer@123"))
                .andExpect(status().is3xxRedirection())
                .andReturn();
        MockHttpSession session = (MockHttpSession) login.getRequest().getSession(false);

        String[] htmlUrls = {
                "/officer/dashboard",
                "/officer/students",
                "/officer/students/new",
                "/officer/students/1",
                "/officer/students/1/edit",
                "/officer/departments",
                "/officer/departments/1/edit",
                "/officer/companies",
                "/officer/companies/new",
                "/officer/companies/1",
                "/officer/companies/1/edit",
                "/officer/jobs",
                "/officer/jobs/new",
                "/officer/jobs/1",
                "/officer/jobs/1/edit",
                "/officer/jobs/1/eligibility",
                "/officer/applications",
                "/officer/applications/1",
                "/officer/applications/7",
                "/officer/interviews",
                "/officer/interviews?applicationId=4",
                "/officer/interviews/rounds",
                "/officer/interviews/rounds?jobId=1",
                "/officer/offers",
                "/officer/offers/new",
                "/officer/announcements",
                "/officer/notifications",
                "/officer/analytics",
                "/officer/analytics?jobId=1&procYear=2026"
        };
        for (String url : htmlUrls) {
            mockMvc.perform(get(url).session(session))
                    .andExpect(status().isOk());
        }

        // Analytics JSON APIs
        String[] jsonUrls = {
                "/officer/analytics/api/summary",
                "/officer/analytics/api/department-placements",
                "/officer/analytics/api/company-selections",
                "/officer/analytics/api/job-applications",
                "/officer/analytics/api/demanded-skills",
                "/officer/analytics/api/year-comparison"
        };
        for (String url : jsonUrls) {
            MvcResult res = mockMvc.perform(get(url).session(session))
                    .andExpect(status().isOk())
                    .andReturn();
            assertThat(res.getResponse().getContentAsString()).isNotBlank();
        }

        // CSV exports
        String[] csvUrls = {
                "/officer/analytics/export/students",
                "/officer/analytics/export/applications",
                "/officer/analytics/export/placements",
                "/officer/analytics/export/offers"
        };
        for (String url : csvUrls) {
            MvcResult res = mockMvc.perform(get(url).session(session))
                    .andExpect(status().isOk())
                    .andReturn();
            assertThat(res.getResponse().getHeader("Content-Disposition")).contains("attachment");
            assertThat(res.getResponse().getContentAsString()).contains("\r\n");
        }
    }

    @Test
    void allStudentPagesRenderAndBlockOfficerRoutes() throws Exception {
        MvcResult login = mockMvc.perform(formLogin("/auth/login")
                        .user("email", "ananya.sharma@college.edu")
                        .password("password", "Student@123"))
                .andExpect(status().is3xxRedirection())
                .andReturn();
        MockHttpSession session = (MockHttpSession) login.getRequest().getSession(false);

        String[] htmlUrls = {
                "/student/dashboard",
                "/student/profile",
                "/student/academics",
                "/student/skills",
                "/student/resumes",
                "/student/drives",
                "/student/drives?eligibleOnly=true",
                "/student/drives/1",
                "/student/drives/3",
                "/student/applications",
                "/student/applications/1",
                "/student/interviews",
                "/student/offers",
                "/student/notifications"
        };
        for (String url : htmlUrls) {
            mockMvc.perform(get(url).session(session))
                    .andExpect(status().isOk());
        }

        // Student blocked from officer route
        mockMvc.perform(get("/officer/dashboard").session(session))
                .andExpect(status().isForbidden());
    }

    @Test
    @org.springframework.transaction.annotation.Transactional
    void newlyRegisteredStudentWithNoAcademicRecordRendersCleanlyAndMissingResumeRedirects() throws Exception {
        // Register brand new student with NO academic record yet
        MvcResult regPage = mockMvc.perform(get("/auth/register")).andExpect(status().isOk()).andReturn();
        // Use csrf() post processor for clean regression test
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/auth/register")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf())
                        .param("fullName", "Fresh NoAcad")
                        .param("email", "fresh.noacad@college.edu")
                        .param("password", "Password@123")
                        .param("confirmPassword", "Password@123")
                        .param("registerNumber", "CS2026701")
                        .param("departmentId", "1")
                        .param("graduationYear", "2026"))
                .andExpect(status().is3xxRedirection());

        MvcResult stuLogin = mockMvc.perform(formLogin("/auth/login")
                        .user("email", "fresh.noacad@college.edu")
                        .password("password", "Password@123"))
                .andExpect(status().is3xxRedirection())
                .andReturn();
        MockHttpSession stuSession = (MockHttpSession) stuLogin.getRequest().getSession(false);

        // Regression: previously crashed HTTP 500 due to th:if + th:replace precedence!
        mockMvc.perform(get("/student/academics").session(stuSession)).andExpect(status().isOk());
        mockMvc.perform(get("/student/dashboard").session(stuSession)).andExpect(status().isOk());
        mockMvc.perform(get("/student/drives").session(stuSession)).andExpect(status().isOk());
        mockMvc.perform(get("/student/drives/3").session(stuSession)).andExpect(status().isOk());

        // Regression: previously returned HTTP 500 when resumeId omitted!
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/student/drives/3/apply")
                        .session(stuSession)
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(status().is3xxRedirection());

        // Officer students list & detail must also render cleanly with null academic record
        MvcResult offLogin = mockMvc.perform(formLogin("/auth/login")
                        .user("email", "officer@careerbridge.edu")
                        .password("password", "Officer@123"))
                .andExpect(status().is3xxRedirection())
                .andReturn();
        MockHttpSession offSession = (MockHttpSession) offLogin.getRequest().getSession(false);
        mockMvc.perform(get("/officer/students").session(offSession)).andExpect(status().isOk());
        mockMvc.perform(get("/officer/students?q=CS2026701").session(offSession)).andExpect(status().isOk());
    }
}
