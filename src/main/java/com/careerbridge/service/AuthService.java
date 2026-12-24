package com.careerbridge.service;

import com.careerbridge.dto.StudentRegistrationDto;
import com.careerbridge.entity.*;
import com.careerbridge.exception.BusinessRuleException;
import com.careerbridge.repository.DepartmentRepository;
import com.careerbridge.repository.RoleRepository;
import com.careerbridge.repository.StudentRepository;
import com.careerbridge.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final DepartmentRepository departmentRepository;
    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository,
                       RoleRepository roleRepository,
                       DepartmentRepository departmentRepository,
                       StudentRepository studentRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.departmentRepository = departmentRepository;
        this.studentRepository = studentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Public registration always creates a STUDENT account with ACTIVE status.
     * Any role field supplied by a client is ignored because this DTO has no role field
     * and the role is resolved server-side from the roles table.
     */
    @Transactional
    public Student registerStudent(StudentRegistrationDto dto) {
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new BusinessRuleException("Passwords do not match.");
        }

        String normalizedEmail = dto.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new BusinessRuleException("An account with this email already exists.");
        }

        String normalizedRegNo = dto.getRegisterNumber().trim().toUpperCase();
        if (studentRepository.existsByRegisterNumberIgnoreCase(normalizedRegNo)) {
            throw new BusinessRuleException("A student with this register number already exists.");
        }

        Department department = departmentRepository.findById(dto.getDepartmentId())
                .orElseThrow(() -> new BusinessRuleException("Selected department does not exist."));

        Role studentRole = roleRepository.findByRoleName(RoleName.STUDENT)
                .orElseGet(() -> roleRepository.save(new Role(RoleName.STUDENT)));

        User user = new User();
        user.setFullName(dto.getFullName().trim());
        user.setEmail(normalizedEmail);
        user.setPasswordHash(passwordEncoder.encode(dto.getPassword()));
        user.setRole(studentRole);
        user.setAccountStatus(AccountStatus.ACTIVE);
        user = userRepository.save(user);

        Student student = new Student();
        student.setUser(user);
        student.setRegisterNumber(normalizedRegNo);
        student.setDepartment(department);
        student.setPhone(dto.getPhone() != null && !dto.getPhone().isBlank() ? dto.getPhone().trim() : null);
        student.setDateOfBirth(dto.getDateOfBirth());
        student.setGraduationYear(dto.getGraduationYear());
        student.setAddress(dto.getAddress() != null && !dto.getAddress().isBlank() ? dto.getAddress().trim() : null);
        return studentRepository.save(student);
    }
}
