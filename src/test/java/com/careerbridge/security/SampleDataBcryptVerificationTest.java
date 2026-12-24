package com.careerbridge.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;

class SampleDataBcryptVerificationTest {

    @Test
    void sampleDataHashesMatchDocumentedDemoPasswords() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String officerHash = "$2a$10$TkxpuKbh5tXvFIbmXZM1Lu7aCpYuYntTDSzdVHxmR14.Xq0TZ/OtW";
        String studentHash = "$2a$10$DvGYzCc044PkDYDhCxLjfev7o.KdwfD8Tl8vqdhQdLRUxiJImCn6y";

        assertThat(encoder.matches("Officer@123", officerHash)).isTrue();
        assertThat(encoder.matches("Student@123", studentHash)).isTrue();
        assertThat(encoder.matches("WrongPassword", officerHash)).isFalse();
    }
}
