package com.careerbridge.config;

import com.careerbridge.entity.AccountStatus;
import com.careerbridge.entity.Role;
import com.careerbridge.entity.RoleName;
import com.careerbridge.entity.User;
import com.careerbridge.repository.RoleRepository;
import com.careerbridge.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Ensures baseline roles exist and optionally bootstraps the first
 * PLACEMENT_OFFICER account from environment variables.
 * Never embeds a hardcoded production password.
 */
@Component
public class OfficerBootstrapRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(OfficerBootstrapRunner.class);

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${careerbridge.admin.email:}")
    private String adminEmail;

    @Value("${careerbridge.admin.password:}")
    private String adminPassword;

    @Value("${careerbridge.admin.name:Placement Officer}")
    private String adminName;

    public OfficerBootstrapRunner(RoleRepository roleRepository,
                                  UserRepository userRepository,
                                  PasswordEncoder passwordEncoder) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        Role studentRole = roleRepository.findByRoleName(RoleName.STUDENT)
                .orElseGet(() -> roleRepository.save(new Role(RoleName.STUDENT)));
        Role officerRole = roleRepository.findByRoleName(RoleName.PLACEMENT_OFFICER)
                .orElseGet(() -> roleRepository.save(new Role(RoleName.PLACEMENT_OFFICER)));

        if (studentRole == null || officerRole == null) {
            return;
        }

        boolean officerExists = userRepository.existsByRole_RoleName(RoleName.PLACEMENT_OFFICER);
        if (!officerExists && adminEmail != null && !adminEmail.isBlank()
                && adminPassword != null && !adminPassword.isBlank()) {
            User officer = new User();
            officer.setFullName((adminName == null || adminName.isBlank()) ? "Placement Officer" : adminName.trim());
            officer.setEmail(adminEmail.trim().toLowerCase());
            officer.setPasswordHash(passwordEncoder.encode(adminPassword));
            officer.setRole(officerRole);
            officer.setAccountStatus(AccountStatus.ACTIVE);
            userRepository.save(officer);
            log.info("Bootstrapped initial PLACEMENT_OFFICER account for {}", officer.getEmail());
        } else if (!officerExists) {
            log.warn("No PLACEMENT_OFFICER account exists. Set CAREERBRIDGE_ADMIN_EMAIL and CAREERBRIDGE_ADMIN_PASSWORD to bootstrap one, or load database/sample_data.sql for development.");
        }
    }
}
