package com.careerbridge.service;

import com.careerbridge.exception.BusinessRuleException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
public class FileStorageService {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("pdf", "doc", "docx");
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "application/pdf",
            "application/msword",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
    );
    private static final byte[] PDF_MAGIC = new byte[]{0x25, 0x50, 0x44, 0x46, 0x2D}; // %PDF-

    private final Path uploadRoot;
    private final long maxBytes;

    public FileStorageService(@Value("${careerbridge.upload.dir:uploads/resumes}") String uploadDir,
                              @Value("${careerbridge.upload.max-bytes:2097152}") long maxBytes) {
        this.uploadRoot = Paths.get(uploadDir).toAbsolutePath().normalize();
        this.maxBytes = maxBytes;
    }

    public StoredFile storeResume(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessRuleException("Please select a resume file to upload.");
        }
        if (file.getSize() > maxBytes) {
            throw new BusinessRuleException("Resume file exceeds the maximum allowed size of " + (maxBytes / (1024 * 1024)) + " MB.");
        }

        String rawName = file.getOriginalFilename() == null ? "" : file.getOriginalFilename();
        String sanitizedOriginal = Paths.get(rawName).getFileName().toString().replaceAll("[^A-Za-z0-9._ -]", "_");
        String extension = extractExtension(sanitizedOriginal);

        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new BusinessRuleException("Only PDF, DOC, and DOCX files are allowed.");
        }

        String contentType = file.getContentType() == null ? "" : file.getContentType().toLowerCase(Locale.ROOT);
        if (!ALLOWED_CONTENT_TYPES.contains(contentType)) {
            throw new BusinessRuleException("Invalid file content type: " + contentType);
        }

        try {
            byte[] bytes = file.getBytes();
            if ("pdf".equals(extension) && !hasPdfMagicBytes(bytes)) {
                throw new BusinessRuleException("The uploaded PDF file appears invalid or corrupted (missing PDF header).");
            }

            Files.createDirectories(uploadRoot);
            String storedFilename = UUID.randomUUID() + "." + extension;
            Path target = resolveSafePath(storedFilename);
            try (InputStream in = file.getInputStream()) {
                Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
            }
            return new StoredFile(sanitizedOriginal, storedFilename, storedFilename, contentType, file.getSize());
        } catch (IOException ex) {
            throw new BusinessRuleException("Failed to store resume file. Please try again.");
        }
    }

    public Resource loadResumeAsResource(String relativePath) {
        Path filePath = resolveSafePath(relativePath);
        if (!Files.exists(filePath) || !Files.isReadable(filePath)) {
            throw new BusinessRuleException("Resume file is not available on disk.");
        }
        try {
            return new UrlResource(filePath.toUri());
        } catch (MalformedURLException ex) {
            throw new BusinessRuleException("Invalid resume file path.");
        }
    }

    public void deleteIfExists(String relativePath) {
        try {
            Path filePath = resolveSafePath(relativePath);
            Files.deleteIfExists(filePath);
        } catch (IOException | BusinessRuleException ignored) {
            // Keep metadata deletion clean if file was already removed externally
        }
    }

    public Path resolveSafePath(String relativePath) {
        if (relativePath == null || relativePath.isBlank()) {
            throw new BusinessRuleException("Invalid file path.");
        }
        Path resolved = uploadRoot.resolve(relativePath).normalize();
        if (!resolved.startsWith(uploadRoot)) {
            throw new BusinessRuleException("Invalid file path (path traversal blocked).");
        }
        return resolved;
    }

    public static boolean hasPdfMagicBytes(byte[] bytes) {
        if (bytes == null || bytes.length < PDF_MAGIC.length) {
            return false;
        }
        for (int i = 0; i < PDF_MAGIC.length; i++) {
            if (bytes[i] != PDF_MAGIC[i]) {
                return false;
            }
        }
        return true;
    }

    private String extractExtension(String filename) {
        int idx = filename.lastIndexOf('.');
        if (idx < 0 || idx == filename.length() - 1) {
            return "";
        }
        return filename.substring(idx + 1).toLowerCase(Locale.ROOT);
    }

    public record StoredFile(
            String originalFilename,
            String storedFilename,
            String relativePath,
            String contentType,
            long fileSizeBytes
    ) {
    }
}
