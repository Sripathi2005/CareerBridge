package com.careerbridge.service;

import com.careerbridge.dto.*;
import com.careerbridge.entity.*;
import com.careerbridge.exception.AccessForbiddenException;
import com.careerbridge.exception.BusinessRuleException;
import com.careerbridge.exception.ResourceNotFoundException;
import com.careerbridge.repository.*;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final DepartmentRepository departmentRepository;
    private final AcademicRecordRepository academicRecordRepository;
    private final AcademicRecordAuditRepository academicRecordAuditRepository;
    private final SkillRepository skillRepository;
    private final StudentSkillRepository studentSkillRepository;
    private final CertificationRepository certificationRepository;
    private final ResumeRepository resumeRepository;
    private final ApplicationRepository applicationRepository;
    private final FileStorageService fileStorageService;
    private final PasswordEncoder passwordEncoder;

    public StudentService(StudentRepository studentRepository,
                          UserRepository userRepository,
                          RoleRepository roleRepository,
                          DepartmentRepository departmentRepository,
                          AcademicRecordRepository academicRecordRepository,
                          AcademicRecordAuditRepository academicRecordAuditRepository,
                          SkillRepository skillRepository,
                          StudentSkillRepository studentSkillRepository,
                          CertificationRepository certificationRepository,
                          ResumeRepository resumeRepository,
                          ApplicationRepository applicationRepository,
                          FileStorageService fileStorageService,
                          PasswordEncoder passwordEncoder) {
        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.departmentRepository = departmentRepository;
        this.academicRecordRepository = academicRecordRepository;
        this.academicRecordAuditRepository = academicRecordAuditRepository;
        this.skillRepository = skillRepository;
        this.studentSkillRepository = studentSkillRepository;
        this.certificationRepository = certificationRepository;
        this.resumeRepository = resumeRepository;
        this.applicationRepository = applicationRepository;
        this.fileStorageService = fileStorageService;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public Page<Student> searchStudents(String query, Long departmentId, Integer graduationYear, Pageable pageable) {
        Specification<Student> spec = (root, cq, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            Join<Student, User> userJoin = root.join("user");

            if (query != null && !query.isBlank()) {
                String pattern = "%" + query.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(userJoin.get("fullName")), pattern),
                        cb.like(cb.lower(userJoin.get("email")), pattern),
                        cb.like(cb.lower(root.get("registerNumber")), pattern)
                ));
            }
            if (departmentId != null) {
                predicates.add(cb.equal(root.get("department").get("departmentId"), departmentId));
            }
            if (graduationYear != null) {
                predicates.add(cb.equal(root.get("graduationYear"), graduationYear));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return studentRepository.findAll(spec, pageable);
    }

    @Transactional(readOnly = true)
    public Student findById(Long studentId) {
        return studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found."));
    }

    @Transactional(readOnly = true)
    public AcademicRecord getAcademicRecord(Long studentId) {
        return academicRecordRepository.findByStudent_StudentId(studentId).orElse(null);
    }

    @Transactional(readOnly = true)
    public List<AcademicRecordAudit> getAcademicAuditHistory(Long studentId) {
        return academicRecordAuditRepository.findByStudent_StudentIdOrderByChangedAtDesc(studentId);
    }

    @Transactional
    public Student updatePersonalProfile(Student student, StudentProfileDto dto) {
        if (dto.getFullName() != null && !dto.getFullName().isBlank()) {
            student.getUser().setFullName(dto.getFullName().trim());
            userRepository.save(student.getUser());
        }
        student.setPhone(blankToNull(dto.getPhone()));
        student.setDateOfBirth(dto.getDateOfBirth());
        student.setAddress(blankToNull(dto.getAddress()));
        return studentRepository.save(student);
    }

    /**
     * Saves or updates a student's academic record.
     * Any student update resets is_verified to FALSE and clears verification metadata.
     */
    @Transactional
    public AcademicRecord saveAcademicRecordByStudent(Student student, AcademicRecordDto dto) {
        AcademicRecord record = academicRecordRepository.findByStudent_StudentId(student.getStudentId())
                .orElseGet(() -> {
                    AcademicRecord r = new AcademicRecord();
                    r.setStudent(student);
                    return r;
                });

        record.setCgpa(dto.getCgpa());
        record.setActiveBacklogs(dto.getActiveBacklogs());
        record.setHistoryBacklogs(dto.getHistoryBacklogs());
        record.setTenthPercentage(dto.getTenthPercentage());
        record.setTwelfthPercentage(dto.getTwelfthPercentage());
        record.setIsVerified(false);
        record.setVerifiedBy(null);
        record.setVerifiedAt(null);
        return academicRecordRepository.save(record);
    }

    @Transactional
    public AcademicRecord verifyAcademicRecord(Long studentId, User officer) {
        AcademicRecord record = academicRecordRepository.findByStudent_StudentId(studentId)
                .orElseThrow(() -> new BusinessRuleException("This student has not submitted an academic record yet."));
        record.setIsVerified(true);
        record.setVerifiedBy(officer);
        record.setVerifiedAt(LocalDateTime.now());
        return academicRecordRepository.save(record);
    }

    @Transactional
    public AcademicRecord revokeAcademicVerification(Long studentId) {
        AcademicRecord record = academicRecordRepository.findByStudent_StudentId(studentId)
                .orElseThrow(() -> new BusinessRuleException("No academic record found for this student."));
        record.setIsVerified(false);
        record.setVerifiedBy(null);
        record.setVerifiedAt(null);
        return academicRecordRepository.save(record);
    }

    @Transactional
    public Student createStudentByOfficer(OfficerStudentFormDto dto) {
        if (dto.getPassword() == null || dto.getPassword().length() < 8) {
            throw new BusinessRuleException("Initial password must be at least 8 characters.");
        }
        String email = dto.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new BusinessRuleException("Email '" + email + "' is already registered.");
        }
        String regNo = dto.getRegisterNumber().trim().toUpperCase();
        if (studentRepository.existsByRegisterNumberIgnoreCase(regNo)) {
            throw new BusinessRuleException("Register number '" + regNo + "' already exists.");
        }
        Department dept = departmentRepository.findById(dto.getDepartmentId())
                .orElseThrow(() -> new BusinessRuleException("Selected department does not exist."));
        Role studentRole = roleRepository.findByRoleName(RoleName.STUDENT)
                .orElseGet(() -> roleRepository.save(new Role(RoleName.STUDENT)));

        User user = new User();
        user.setFullName(dto.getFullName().trim());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(dto.getPassword()));
        user.setRole(studentRole);
        user.setAccountStatus(dto.getAccountStatus() != null ? dto.getAccountStatus() : AccountStatus.ACTIVE);
        user = userRepository.save(user);

        Student student = new Student();
        student.setUser(user);
        student.setRegisterNumber(regNo);
        student.setDepartment(dept);
        student.setPhone(blankToNull(dto.getPhone()));
        student.setDateOfBirth(dto.getDateOfBirth());
        student.setGraduationYear(dto.getGraduationYear());
        student.setAddress(blankToNull(dto.getAddress()));
        return studentRepository.save(student);
    }

    @Transactional
    public Student updateStudentByOfficer(Long studentId, OfficerStudentFormDto dto) {
        Student student = findById(studentId);
        String regNo = dto.getRegisterNumber().trim().toUpperCase();
        if (studentRepository.existsByRegisterNumberIgnoreCaseAndStudentIdNot(regNo, studentId)) {
            throw new BusinessRuleException("Register number '" + regNo + "' is already used by another student.");
        }
        String email = dto.getEmail().trim().toLowerCase();
        User user = student.getUser();
        if (!user.getEmail().equalsIgnoreCase(email) && userRepository.existsByEmailIgnoreCase(email)) {
            throw new BusinessRuleException("Email '" + email + "' is already used by another account.");
        }
        Department dept = departmentRepository.findById(dto.getDepartmentId())
                .orElseThrow(() -> new BusinessRuleException("Selected department does not exist."));

        user.setFullName(dto.getFullName().trim());
        user.setEmail(email);
        if (dto.getAccountStatus() != null) {
            user.setAccountStatus(dto.getAccountStatus());
        }
        userRepository.save(user);

        student.setRegisterNumber(regNo);
        student.setDepartment(dept);
        student.setPhone(blankToNull(dto.getPhone()));
        student.setDateOfBirth(dto.getDateOfBirth());
        student.setGraduationYear(dto.getGraduationYear());
        student.setAddress(blankToNull(dto.getAddress()));
        return studentRepository.save(student);
    }

    @Transactional
    public void setStudentAccountStatus(Long studentId, AccountStatus status) {
        Student student = findById(studentId);
        student.getUser().setAccountStatus(status);
        userRepository.save(student.getUser());
    }

    // Skills
    @Transactional(readOnly = true)
    public List<StudentSkill> getStudentSkills(Long studentId) {
        return studentSkillRepository.findByStudent_StudentIdOrderBySkill_SkillNameAsc(studentId);
    }

    @Transactional
    public StudentSkill addStudentSkill(Student student, StudentSkillDto dto) {
        Skill skill;
        if (dto.getNewSkillName() != null && !dto.getNewSkillName().isBlank()) {
            String cleanName = dto.getNewSkillName().trim();
            skill = skillRepository.findBySkillNameIgnoreCase(cleanName)
                    .orElseGet(() -> skillRepository.save(new Skill(cleanName)));
        } else if (dto.getSkillId() != null) {
            skill = skillRepository.findById(dto.getSkillId())
                    .orElseThrow(() -> new BusinessRuleException("Selected skill does not exist."));
        } else {
            throw new BusinessRuleException("Select an existing skill or enter a new skill name.");
        }

        StudentSkillId id = new StudentSkillId(student.getStudentId(), skill.getSkillId());
        StudentSkill ss = studentSkillRepository.findById(id)
                .orElseGet(() -> new StudentSkill(student, skill, dto.getProficiency()));
        ss.setProficiency(dto.getProficiency());
        return studentSkillRepository.save(ss);
    }

    @Transactional
    public void removeStudentSkill(Student student, Long skillId) {
        studentSkillRepository.deleteByStudent_StudentIdAndSkill_SkillId(student.getStudentId(), skillId);
    }

    // Certifications
    @Transactional(readOnly = true)
    public List<Certification> getCertifications(Long studentId) {
        return certificationRepository.findByStudent_StudentIdOrderByIssueDateDesc(studentId);
    }

    @Transactional
    public Certification addCertification(Student student, CertificationDto dto) {
        Certification cert = new Certification();
        cert.setStudent(student);
        cert.setTitle(dto.getTitle().trim());
        cert.setIssuer(dto.getIssuer().trim());
        cert.setIssueDate(dto.getIssueDate());
        cert.setCredentialUrl(blankToNull(dto.getCredentialUrl()));
        return certificationRepository.save(cert);
    }

    @Transactional
    public void deleteCertification(Student student, Long certificationId) {
        Certification cert = certificationRepository
                .findByCertificationIdAndStudent_StudentId(certificationId, student.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Certification not found."));
        certificationRepository.delete(cert);
    }

    // Resumes
    @Transactional(readOnly = true)
    public List<Resume> getResumes(Long studentId) {
        return resumeRepository.findByStudent_StudentIdOrderByIsPrimaryDescUploadedAtDesc(studentId);
    }

    @Transactional
    public Resume uploadResume(Student student, MultipartFile file, boolean makePrimary) {
        FileStorageService.StoredFile stored = fileStorageService.storeResume(file);
        List<Resume> existing = resumeRepository.findByStudent_StudentIdOrderByIsPrimaryDescUploadedAtDesc(student.getStudentId());
        boolean shouldBePrimary = makePrimary || existing.isEmpty();
        if (shouldBePrimary) {
            for (Resume r : existing) {
                if (Boolean.TRUE.equals(r.getIsPrimary())) {
                    r.setIsPrimary(false);
                    resumeRepository.save(r);
                }
            }
        }
        Resume resume = new Resume();
        resume.setStudent(student);
        resume.setOriginalFilename(stored.originalFilename());
        resume.setStoredFilename(stored.storedFilename());
        resume.setRelativePath(stored.relativePath());
        resume.setContentType(stored.contentType());
        resume.setFileSizeBytes(stored.fileSizeBytes());
        resume.setIsPrimary(shouldBePrimary);
        return resumeRepository.save(resume);
    }

    @Transactional
    public void setPrimaryResume(Student student, Long resumeId) {
        Resume target = resumeRepository.findByResumeIdAndStudent_StudentId(resumeId, student.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Resume not found."));
        List<Resume> all = resumeRepository.findByStudent_StudentIdOrderByIsPrimaryDescUploadedAtDesc(student.getStudentId());
        for (Resume r : all) {
            r.setIsPrimary(r.getResumeId().equals(target.getResumeId()));
            resumeRepository.save(r);
        }
    }

    @Transactional
    public void deleteResume(Student student, Long resumeId) {
        Resume target = resumeRepository.findByResumeIdAndStudent_StudentId(resumeId, student.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Resume not found."));
        if (applicationRepository.existsByResume_ResumeId(resumeId)) {
            throw new BusinessRuleException("Cannot delete this resume because it is attached to an existing application.");
        }
        fileStorageService.deleteIfExists(target.getRelativePath());
        boolean wasPrimary = Boolean.TRUE.equals(target.getIsPrimary());
        resumeRepository.delete(target);

        if (wasPrimary) {
            List<Resume> remaining = resumeRepository.findByStudent_StudentIdOrderByIsPrimaryDescUploadedAtDesc(student.getStudentId());
            if (!remaining.isEmpty()) {
                Resume first = remaining.get(0);
                first.setIsPrimary(true);
                resumeRepository.save(first);
            }
        }
    }

    @Transactional(readOnly = true)
    public Resume getResumeForDownload(Long resumeId, User requester) {
        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new ResourceNotFoundException("Resume not found."));
        if (requester.getRole().getRoleName() == RoleName.PLACEMENT_OFFICER) {
            return resume;
        }
        if (!resume.getStudent().getUser().getUserId().equals(requester.getUserId())) {
            throw new AccessForbiddenException("You do not have permission to download this resume.");
        }
        return resume;
    }

    @Transactional(readOnly = true)
    public int calculateProfileCompletion(Student student) {
        int total = 7;
        int filled = 1; // base registration exists
        if (student.getPhone() != null && !student.getPhone().isBlank()) filled++;
        if (student.getDateOfBirth() != null) filled++;
        if (student.getAddress() != null && !student.getAddress().isBlank()) filled++;
        if (academicRecordRepository.findByStudent_StudentId(student.getStudentId()).isPresent()) filled++;
        if (studentSkillRepository.countByStudent_StudentId(student.getStudentId()) > 0) filled++;
        if (resumeRepository.countByStudent_StudentId(student.getStudentId()) > 0) filled++;
        return (int) Math.round((filled * 100.0) / total);
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
