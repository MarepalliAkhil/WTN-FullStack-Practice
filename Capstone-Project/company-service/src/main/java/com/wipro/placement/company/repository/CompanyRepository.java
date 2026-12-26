package com.wipro.placement.company.repository;

import com.wipro.placement.company.entity.Company;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CompanyRepository extends JpaRepository<Company, Integer> {

    List<Company> findAllByOrderByNameAsc();

    boolean existsByNameIgnoreCase(String name);

    Optional<Company> findFirstByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndCompanyIdNot(String name, Integer companyId);
}
