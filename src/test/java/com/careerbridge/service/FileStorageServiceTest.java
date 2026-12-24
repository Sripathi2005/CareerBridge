package com.careerbridge.service;

import com.careerbridge.exception.BusinessRuleException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FileStorageServiceTest {

    @TempDir
    Path tempDir;

    @Test
    void storesValidPdfAndGeneratesUuidFilename() {
        FileStorageService service = new FileStorageService(tempDir.toString(), 2_097_152);
        byte[] content = "%PDF-1.4\nSample Resume Content".getBytes(StandardCharsets.UTF_8);
        MockMultipartFile file = new MockMultipartFile("file", "my resume.pdf", "application/pdf", content);

        FileStorageService.StoredFile stored = service.storeResume(file);
        assertThat(stored.storedFilename()).endsWith(".pdf");
        assertThat(stored.storedFilename()).isNotEqualTo("my resume.pdf");
        assertThat(service.loadResumeAsResource(stored.relativePath()).exists()).isTrue();
    }

    @Test
    void rejectsFakePdfMissingMagicBytes() {
        FileStorageService service = new FileStorageService(tempDir.toString(), 2_097_152);
        byte[] fakeContent = "not actually a pdf".getBytes(StandardCharsets.UTF_8);
        MockMultipartFile file = new MockMultipartFile("file", "fake.pdf", "application/pdf", fakeContent);

        assertThatThrownBy(() -> service.storeResume(file))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("PDF header");
    }

    @Test
    void rejectsDisallowedExtensionAndOversizedFiles() {
        FileStorageService service = new FileStorageService(tempDir.toString(), 100);
        MockMultipartFile exe = new MockMultipartFile("file", "bad.exe", "application/octet-stream", new byte[]{1, 2, 3});
        assertThatThrownBy(() -> service.storeResume(exe)).isInstanceOf(BusinessRuleException.class);

        byte[] large = new byte[200];
        MockMultipartFile bigPdf = new MockMultipartFile("file", "big.pdf", "application/pdf", large);
        assertThatThrownBy(() -> service.storeResume(bigPdf))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("maximum allowed size");
    }

    @Test
    void blocksPathTraversalAttempts() {
        FileStorageService service = new FileStorageService(tempDir.toString(), 2_097_152);
        assertThatThrownBy(() -> service.resolveSafePath("../../etc/passwd"))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("path traversal");
    }
}
