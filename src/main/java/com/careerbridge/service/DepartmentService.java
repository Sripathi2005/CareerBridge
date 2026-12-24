package com.careerbridge.service;

import com.careerbridge.dto.DepartmentDto;
import com.careerbridge.entity.Department;
import com.careerbridge.exception.BusinessRuleException;
import com.careerbridge.exception.ResourceNotFoundException;
import com.careerbridge.repository.DepartmentRepository;
import com.careerbridge.repository.StudentRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final StudentRepository studentRepository;

    public DepartmentService(DepartmentRepository departmentRepository,
                             StudentRepository studentRepository) {
        this.departmentRepository = departmentRepository;
        this.studentRepository = studentRepository;
    }

    @Transactional(readOnly = true)
    public List<Department> findAll() {
        return departmentRepository.findAll(Sort.by("code"));
    }

    @Transactional(readOnly = true)
    public Map<Long, Long> getStudentCountsByDepartment() {
        Map<Long, Long> counts = new LinkedHashMap<>();
        for (Department dept : findAll()) {
            counts.put(dept.getDepartmentId(), studentRepository.countByDepartment_DepartmentId(dept.getDepartmentId()));
        }
        return counts;
    }

    @Transactional(readOnly = true)
    public Department findById(Long id) {
        return departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found."));
    }

    @Transactional
    public Department create(DepartmentDto dto) {
        String code = dto.getCode().trim().toUpperCase();
        String name = dto.getName().trim();
        if (departmentRepository.existsByCodeIgnoreCase(code)) {
            throw new BusinessRuleException("Department code '" + code + "' already exists.");
        }
        if (departmentRepository.existsByNameIgnoreCase(name)) {
            throw new BusinessRuleException("Department name '" + name + "' already exists.");
        }
        return departmentRepository.save(new Department(code, name));
    }

    @Transactional
    public Department update(Long id, DepartmentDto dto) {
        Department dept = findById(id);
        String code = dto.getCode().trim().toUpperCase();
        String name = dto.getName().trim();
        if (departmentRepository.existsByCodeIgnoreCaseAndDepartmentIdNot(code, id)) {
            throw new BusinessRuleException("Department code '" + code + "' is already used by another department.");
        }
        if (departmentRepository.existsByNameIgnoreCaseAndDepartmentIdNot(name, id)) {
            throw new BusinessRuleException("Department name '" + name + "' is already used by another department.");
        }
        dept.setCode(code);
        dept.setName(name);
        return departmentRepository.save(dept);
    }

    @Transactional
    public void delete(Long id) {
        Department dept = findById(id);
        long studentCount = studentRepository.countByDepartment_DepartmentId(id);
        if (studentCount > 0) {
            throw new BusinessRuleException(
                    "Cannot delete department '" + dept.getCode() + "' because " + studentCount + " student(s) belong to it.");
        }
        departmentRepository.delete(dept);
    }
}
