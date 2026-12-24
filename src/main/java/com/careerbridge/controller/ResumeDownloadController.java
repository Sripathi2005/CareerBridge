package com.careerbridge.controller;

import com.careerbridge.entity.Resume;
import com.careerbridge.entity.User;
import com.careerbridge.security.SecurityContextHelper;
import com.careerbridge.service.FileStorageService;
import com.careerbridge.service.StudentService;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.nio.charset.StandardCharsets;

@Controller
@RequestMapping("/resumes")
public class ResumeDownloadController {

    private final StudentService studentService;
    private final FileStorageService fileStorageService;
    private final SecurityContextHelper securityContextHelper;

    public ResumeDownloadController(StudentService studentService,
                                    FileStorageService fileStorageService,
                                    SecurityContextHelper securityContextHelper) {
        this.studentService = studentService;
        this.fileStorageService = fileStorageService;
        this.securityContextHelper = securityContextHelper;
    }

    @GetMapping("/{resumeId}/download")
    public ResponseEntity<Resource> downloadResume(@PathVariable Long resumeId) {
        User requester = securityContextHelper.getCurrentUser();
        Resume resume = studentService.getResumeForDownload(resumeId, requester);
        Resource resource = fileStorageService.loadResumeAsResource(resume.getRelativePath());

        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(resume.getOriginalFilename(), StandardCharsets.UTF_8)
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .contentType(MediaType.parseMediaType(resume.getContentType()))
                .body(resource);
    }
}
