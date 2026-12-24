package com.careerbridge.service;

import com.careerbridge.dto.JobPostingDto;
import com.careerbridge.entity.*;
import com.careerbridge.exception.BusinessRuleException;
import com.careerbridge.exception.ResourceNotFoundException;
import com.careerbridge.repository.*;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class JobPostingService {

    private final JobPostingRepository jobPostingRepository;
    private final CompanyRepository companyRepository;
    private final DepartmentRepository departmentRepository;
    private final SkillRepository skillRepository;
    private final ApplicationRepository applicationRepository;
    private final StudentRepository studentRepository;
    private final NotificationService notificationService;

    public JobPostingService(JobPostingRepository jobPostingRepository,
                             CompanyRepository companyRepository,
                             DepartmentRepository departmentRepository,
                             SkillRepository skillRepository,
                             ApplicationRepository applicationRepository,
                             StudentRepository studentRepository,
                             NotificationService notificationService) {
        this.jobPostingRepository = jobPostingRepository;
        this.companyRepository = companyRepository;
        this.departmentRepository = departmentRepository;
        this.skillRepository = skillRepository;
        this.applicationRepository = applicationRepository;
        this.studentRepository = studentRepository;
        this.notificationService = notificationService;
    }

    @Transactional(readOnly = true)
    public Page<JobPosting> searchJobs(String query, JobStatus status, Long departmentId, Pageable pageable) {
        Specification<JobPosting> spec = (root, cq, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            Join<JobPosting, Company> companyJoin = root.join("company");
            if (query != null && !query.isBlank()) {
                String pattern = "%" + query.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("jobTitle")), pattern),
                        cb.like(cb.lower(companyJoin.get("companyName")), pattern),
                        cb.like(cb.lower(root.get("jobLocation")), pattern)
                ));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (departmentId != null) {
                // Job is open to departmentId if eligible_departments is empty OR contains departmentId
                cq.distinct(true);
                Predicate emptyDepts = cb.isEmpty(root.get("eligibleDepartments"));
                Join<JobPosting, Department> deptJoin = root.join("eligibleDepartments", jakarta.persistence.criteria.JoinType.LEFT);
                predicates.add(cb.or(emptyDepts, cb.equal(deptJoin.get("departmentId"), departmentId)));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return jobPostingRepository.findAll(spec, pageable);
    }

    @Transactional(readOnly = true)
    public List<JobPosting> findByCompany(Long companyId) {
        return jobPostingRepository.findByCompany_CompanyIdOrderByCreatedAtDesc(companyId);
    }

    @Transactional(readOnly = true)
    public JobPosting findById(Long jobId) {
        return jobPostingRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job drive not found."));
    }

    @Transactional(readOnly = true)
    public boolean hasApplications(Long jobId) {
        return applicationRepository.existsByJob_JobId(jobId);
    }

    @Transactional
    public JobPosting createDraft(JobPostingDto dto, User officer) {
        validatePackageRange(dto);
        Company company = companyRepository.findById(dto.getCompanyId())
                .orElseThrow(() -> new BusinessRuleException("Selected company does not exist."));

        JobPosting job = new JobPosting();
        job.setCompany(company);
        job.setCreatedBy(officer);
        job.setStatus(JobStatus.DRAFT);
        applyBasicFields(job, dto);

        JobEligibility eligibility = new JobEligibility();
        applyEligibilityFields(eligibility, dto);
        job.setEligibility(eligibility);

        applyCollections(job, dto);
        return jobPostingRepository.save(job);
    }

    /**
     * Updates an existing job drive.
     * Documented rule: once applications exist, eligibility criteria and graduation year
     * cannot be modified to preserve fairness and audit consistency.
     */
    @Transactional
    public JobPosting update(Long jobId, JobPostingDto dto) {
        validatePackageRange(dto);
        JobPosting job = findById(jobId);
        if (job.getStatus() == JobStatus.CANCELLED || job.getStatus() == JobStatus.CLOSED) {
            throw new BusinessRuleException("Closed or cancelled job drives cannot be edited.");
        }

        boolean hasApps = applicationRepository.existsByJob_JobId(jobId);
        Company company = companyRepository.findById(dto.getCompanyId())
                .orElseThrow(() -> new BusinessRuleException("Selected company does not exist."));

        if (!hasApps) {
            job.setCompany(company);
            job.setGraduationYear(dto.getGraduationYear());
            JobEligibility eligibility = job.getEligibility() != null ? job.getEligibility() : new JobEligibility();
            applyEligibilityFields(eligibility, dto);
            job.setEligibility(eligibility);
            applyCollections(job, dto);
        }

        // Allowed limited edits even after applications exist
        job.setJobTitle(dto.getJobTitle().trim());
        job.setJobDescription(dto.getJobDescription().trim());
        job.setJobLocation(dto.getJobLocation().trim());
        job.setEmploymentType(dto.getEmploymentType());
        job.setPackageMin(dto.getPackageMin());
        job.setPackageMax(dto.getPackageMax());
        job.setApplicationDeadline(dto.getApplicationDeadline());

        return jobPostingRepository.save(job);
    }

    @Transactional
    public JobPosting publish(Long jobId) {
        JobPosting job = findById(jobId);
        if (job.getStatus() != JobStatus.DRAFT) {
            throw new BusinessRuleException("Only DRAFT job drives can be published.");
        }
        if (job.getEligibility() == null) {
            throw new BusinessRuleException("Configure eligibility criteria before publishing this drive.");
        }
        job.setStatus(JobStatus.PUBLISHED);
        JobPosting saved = jobPostingRepository.save(job);

        // Notify matching active students
        Set<Long> eligibleDeptIds = new HashSet<>();
        for (Department d : saved.getEligibleDepartments()) {
            eligibleDeptIds.add(d.getDepartmentId());
        }
        List<Student> cohort = studentRepository.findByGraduationYear(saved.getGraduationYear());
        for (Student student : cohort) {
            if (student.getUser().getAccountStatus() != AccountStatus.ACTIVE) {
                continue;
            }
            if (!eligibleDeptIds.isEmpty() && !eligibleDeptIds.contains(student.getDepartment().getDepartmentId())) {
                continue;
            }
            notificationService.notifyUser(
                    student.getUser(),
                    "New Drive: " + saved.getCompany().getCompanyName(),
                    saved.getJobTitle() + " (" + saved.getPackageMin() + "–" + saved.getPackageMax() + " LPA) is now open.",
                    NotificationType.JOB_PUBLISHED,
                    "JOB",
                    saved.getJobId()
            );
        }
        return saved;
    }

    @Transactional
    public JobPosting close(Long jobId) {
        JobPosting job = findById(jobId);
        if (job.getStatus() != JobStatus.PUBLISHED) {
            throw new BusinessRuleException("Only PUBLISHED job drives can be closed.");
        }
        job.setStatus(JobStatus.CLOSED);
        return jobPostingRepository.save(job);
    }

    @Transactional
    public JobPosting cancel(Long jobId) {
        JobPosting job = findById(jobId);
        if (job.getStatus() == JobStatus.CANCELLED) {
            throw new BusinessRuleException("This job drive is already cancelled.");
        }
        job.setStatus(JobStatus.CANCELLED);
        return jobPostingRepository.save(job);
    }

    public JobPostingDto toDto(JobPosting job) {
        JobPostingDto dto = new JobPostingDto();
        dto.setJobId(job.getJobId());
        dto.setCompanyId(job.getCompany().getCompanyId());
        dto.setJobTitle(job.getJobTitle());
        dto.setJobDescription(job.getJobDescription());
        dto.setJobLocation(job.getJobLocation());
        dto.setEmploymentType(job.getEmploymentType());
        dto.setPackageMin(job.getPackageMin());
        dto.setPackageMax(job.getPackageMax());
        dto.setGraduationYear(job.getGraduationYear());
        dto.setApplicationDeadline(job.getApplicationDeadline());

        if (job.getEligibility() != null) {
            dto.setMinCgpa(job.getEligibility().getMinCgpa());
            dto.setMaxActiveBacklogs(job.getEligibility().getMaxActiveBacklogs());
            dto.setMaxHistoryBacklogs(job.getEligibility().getMaxHistoryBacklogs());
            dto.setMinTenthPercentage(job.getEligibility().getMinTenthPercentage());
            dto.setMinTwelfthPercentage(job.getEligibility().getMinTwelfthPercentage());
        }
        for (Department d : job.getEligibleDepartments()) {
            dto.getEligibleDepartmentIds().add(d.getDepartmentId());
        }
        for (Skill s : job.getRequiredSkills()) {
            dto.getRequiredSkillIds().add(s.getSkillId());
        }
        return dto;
    }

    private void validatePackageRange(JobPostingDto dto) {
        if (dto.getPackageMin() != null && dto.getPackageMax() != null
                && dto.getPackageMax().compareTo(dto.getPackageMin()) < 0) {
            throw new BusinessRuleException("Maximum package must be greater than or equal to minimum package.");
        }
    }

    private void applyBasicFields(JobPosting job, JobPostingDto dto) {
        job.setJobTitle(dto.getJobTitle().trim());
        job.setJobDescription(dto.getJobDescription().trim());
        job.setJobLocation(dto.getJobLocation().trim());
        job.setEmploymentType(dto.getEmploymentType());
        job.setPackageMin(dto.getPackageMin());
        job.setPackageMax(dto.getPackageMax());
        job.setGraduationYear(dto.getGraduationYear());
        job.setApplicationDeadline(dto.getApplicationDeadline());
    }

    private void applyEligibilityFields(JobEligibility elig, JobPostingDto dto) {
        elig.setMinCgpa(dto.getMinCgpa());
        elig.setMaxActiveBacklogs(dto.getMaxActiveBacklogs());
        elig.setMaxHistoryBacklogs(dto.getMaxHistoryBacklogs());
        elig.setMinTenthPercentage(dto.getMinTenthPercentage());
        elig.setMinTwelfthPercentage(dto.getMinTwelfthPercentage());
    }

    private void applyCollections(JobPosting job, JobPostingDto dto) {
        Set<Department> depts = new HashSet<>();
        if (dto.getEligibleDepartmentIds() != null && !dto.getEligibleDepartmentIds().isEmpty()) {
            depts.addAll(departmentRepository.findAllById(dto.getEligibleDepartmentIds()));
        }
        job.setEligibleDepartments(depts);

        Set<Skill> skills = new HashSet<>();
        if (dto.getRequiredSkillIds() != null && !dto.getRequiredSkillIds().isEmpty()) {
            skills.addAll(skillRepository.findAllById(dto.getRequiredSkillIds()));
        }
        job.setRequiredSkills(skills);
    }
}
