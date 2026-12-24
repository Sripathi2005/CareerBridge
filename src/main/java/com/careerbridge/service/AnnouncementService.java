package com.careerbridge.service;

import com.careerbridge.entity.*;
import com.careerbridge.exception.BusinessRuleException;
import com.careerbridge.repository.AnnouncementRepository;
import com.careerbridge.repository.DepartmentRepository;
import com.careerbridge.repository.StudentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class AnnouncementService {

    private final AnnouncementRepository announcementRepository;
    private final DepartmentRepository departmentRepository;
    private final StudentRepository studentRepository;
    private final NotificationService notificationService;

    public AnnouncementService(AnnouncementRepository announcementRepository,
                               DepartmentRepository departmentRepository,
                               StudentRepository studentRepository,
                               NotificationService notificationService) {
        this.announcementRepository = announcementRepository;
        this.departmentRepository = departmentRepository;
        this.studentRepository = studentRepository;
        this.notificationService = notificationService;
    }

    @Transactional(readOnly = true)
    public Page<Announcement> listAll(Pageable pageable) {
        return announcementRepository.findAllByOrderByCreatedAtDesc(pageable);
    }

    @Transactional(readOnly = true)
    public List<Announcement> getRecentForStudent(Student student) {
        return announcementRepository.findTop5ByOrderByCreatedAtDesc().stream()
                .filter(a -> matchesStudent(a, student))
                .toList();
    }

    @Transactional
    public Announcement createAndBroadcast(String title, String message, AnnouncementScope scope,
                                           List<Long> departmentIds, String yearsCsv, User officer) {
        if (title == null || title.isBlank() || message == null || message.isBlank()) {
            throw new BusinessRuleException("Title and message are required.");
        }
        if (scope == null) {
            scope = AnnouncementScope.ALL;
        }

        Set<Department> targetDepts = new HashSet<>();
        if (scope == AnnouncementScope.DEPARTMENTS || scope == AnnouncementScope.DEPARTMENTS_AND_YEARS) {
            if (departmentIds == null || departmentIds.isEmpty()) {
                throw new BusinessRuleException("Select at least one target department.");
            }
            targetDepts.addAll(departmentRepository.findAllById(departmentIds));
        }

        Set<Integer> targetYears = new HashSet<>();
        if (scope == AnnouncementScope.YEARS || scope == AnnouncementScope.DEPARTMENTS_AND_YEARS) {
            targetYears.addAll(parseYears(yearsCsv));
            if (targetYears.isEmpty()) {
                throw new BusinessRuleException("Enter at least one valid graduation year (e.g. 2026).");
            }
        }

        Announcement ann = new Announcement();
        ann.setTitle(title.trim());
        ann.setMessage(message.trim());
        ann.setTargetScope(scope);
        ann.setCreatedBy(officer);
        ann.setTargetDepartments(targetDepts);
        ann.setTargetYears(targetYears);
        ann = announcementRepository.save(ann);

        // Fan out notifications to matching active students
        for (Student student : studentRepository.findAll()) {
            if (student.getUser().getAccountStatus() != AccountStatus.ACTIVE) {
                continue;
            }
            if (matchesStudent(ann, student)) {
                notificationService.notifyUser(
                        student.getUser(),
                        ann.getTitle(),
                        ann.getMessage(),
                        NotificationType.ANNOUNCEMENT,
                        "ANNOUNCEMENT",
                        ann.getAnnouncementId()
                );
            }
        }
        return ann;
    }

    public boolean matchesStudent(Announcement ann, Student student) {
        if (ann.getTargetScope() == AnnouncementScope.ALL) {
            return true;
        }
        boolean deptMatch = ann.getTargetDepartments().stream()
                .anyMatch(d -> d.getDepartmentId().equals(student.getDepartment().getDepartmentId()));
        boolean yearMatch = ann.getTargetYears().contains(student.getGraduationYear());

        return switch (ann.getTargetScope()) {
            case ALL -> true;
            case DEPARTMENTS -> deptMatch;
            case YEARS -> yearMatch;
            case DEPARTMENTS_AND_YEARS -> deptMatch && yearMatch;
        };
    }

    private Set<Integer> parseYears(String yearsCsv) {
        Set<Integer> years = new HashSet<>();
        if (yearsCsv == null || yearsCsv.isBlank()) {
            return years;
        }
        for (String token : yearsCsv.split("[,\\s]+")) {
            if (!token.isBlank()) {
                try {
                    int year = Integer.parseInt(token.trim());
                    if (year >= 2000 && year <= 2100) {
                        years.add(year);
                    }
                } catch (NumberFormatException ignored) {
                    throw new BusinessRuleException("Invalid graduation year: " + token);
                }
            }
        }
        return years;
    }
}
