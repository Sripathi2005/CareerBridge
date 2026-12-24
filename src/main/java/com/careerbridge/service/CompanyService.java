package com.careerbridge.service;

import com.careerbridge.dto.CompanyDto;
import com.careerbridge.entity.Company;
import com.careerbridge.exception.BusinessRuleException;
import com.careerbridge.exception.ResourceNotFoundException;
import com.careerbridge.repository.CompanyRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CompanyService {

    private final CompanyRepository companyRepository;

    public CompanyService(CompanyRepository companyRepository) {
        this.companyRepository = companyRepository;
    }

    @Transactional(readOnly = true)
    public List<Company> findAll() {
        return companyRepository.findAll(Sort.by("companyName"));
    }

    @Transactional(readOnly = true)
    public Page<Company> search(String query, Pageable pageable) {
        if (query == null || query.isBlank()) {
            return companyRepository.findAll(pageable);
        }
        String q = query.trim();
        return companyRepository
                .findByCompanyNameContainingIgnoreCaseOrIndustryContainingIgnoreCaseOrLocationContainingIgnoreCase(
                        q, q, q, pageable);
    }

    @Transactional(readOnly = true)
    public Company findById(Long id) {
        return companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found."));
    }

    @Transactional
    public Company create(CompanyDto dto) {
        String name = dto.getCompanyName().trim();
        if (companyRepository.existsByCompanyNameIgnoreCase(name)) {
            throw new BusinessRuleException("Company '" + name + "' already exists.");
        }
        Company company = new Company();
        applyFields(company, dto);
        return companyRepository.save(company);
    }

    @Transactional
    public Company update(Long id, CompanyDto dto) {
        Company company = findById(id);
        String name = dto.getCompanyName().trim();
        if (companyRepository.existsByCompanyNameIgnoreCaseAndCompanyIdNot(name, id)) {
            throw new BusinessRuleException("Another company named '" + name + "' already exists.");
        }
        applyFields(company, dto);
        return companyRepository.save(company);
    }

    private void applyFields(Company c, CompanyDto dto) {
        c.setCompanyName(dto.getCompanyName().trim());
        c.setIndustry(dto.getIndustry().trim());
        c.setWebsite(blankToNull(dto.getWebsite()));
        c.setLocation(dto.getLocation().trim());
        c.setDescription(blankToNull(dto.getDescription()));
        c.setContactPerson(blankToNull(dto.getContactPerson()));
        c.setContactEmail(blankToNull(dto.getContactEmail()));
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
