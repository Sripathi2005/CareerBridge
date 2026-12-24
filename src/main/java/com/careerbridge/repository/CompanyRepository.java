package com.careerbridge.repository;

import com.careerbridge.entity.Company;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CompanyRepository extends JpaRepository<Company, Long> {
    boolean existsByCompanyNameIgnoreCase(String companyName);
    boolean existsByCompanyNameIgnoreCaseAndCompanyIdNot(String companyName, Long companyId);
    Page<Company> findByCompanyNameContainingIgnoreCaseOrIndustryContainingIgnoreCaseOrLocationContainingIgnoreCase(
            String name, String industry, String location, Pageable pageable);
}
