package com.careerbridge;

import com.careerbridge.entity.Department;
import com.careerbridge.entity.Role;
import com.careerbridge.entity.RoleName;
import com.careerbridge.repository.DepartmentRepository;
import com.careerbridge.repository.RoleRepository;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Tag("integration")
@Transactional
class SchemaValidationSmokeTest {

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Test
    void contextLoadsAndRepositoriesPersistAgainstValidatedMySqlSchema() {
        Role role = roleRepository.findByRoleName(RoleName.STUDENT)
                .orElseGet(() -> roleRepository.save(new Role(RoleName.STUDENT)));
        assertThat(role.getRoleId()).isNotNull();

        Department dept = departmentRepository.findByCodeIgnoreCase("SMOKE")
                .orElseGet(() -> departmentRepository.save(new Department("SMOKE", "Smoke Test Department")));
        assertThat(dept.getDepartmentId()).isNotNull();
        assertThat(departmentRepository.existsByCodeIgnoreCase("SMOKE")).isTrue();
    }
}
