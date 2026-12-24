package com.careerbridge.integration;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests verifying Spring Security rules against real careerbridge_test_db
 * loaded with database/sample_data.sql.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Tag("integration")
class AuthIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void anonymousUserIsRedirectedToLogin() throws Exception {
        mockMvc.perform(get("/student/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/auth/login"));
    }

    @Test
    void officerLoginRedirectsToOfficerDashboard() throws Exception {
        mockMvc.perform(formLogin("/auth/login")
                        .user("email", "officer@careerbridge.edu")
                        .password("password", "Officer@123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/officer/dashboard"));
    }

    @Test
    void studentLoginRedirectsToStudentDashboard() throws Exception {
        mockMvc.perform(formLogin("/auth/login")
                        .user("email", "ananya.sharma@college.edu")
                        .password("password", "Student@123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/student/dashboard"));
    }

    @Test
    void invalidLoginRedirectsWithError() throws Exception {
        mockMvc.perform(formLogin("/auth/login")
                        .user("email", "officer@careerbridge.edu")
                        .password("password", "WrongPass"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/auth/login?error=true"));
    }

    @Test
    void inactiveUserIsBlockedAndRedirectedToInactivePage() throws Exception {
        mockMvc.perform(formLogin("/auth/login")
                        .user("email", "inactive.user@college.edu")
                        .password("password", "Student@123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/auth/inactive"));
    }

    @Test
    void roleBoundariesBlockCrossRoleAccess() throws Exception {
        mockMvc.perform(get("/officer/dashboard").with(user("student").roles("STUDENT")))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/student/dashboard").with(user("officer").roles("PLACEMENT_OFFICER")))
                .andExpect(status().isForbidden());
    }
}
