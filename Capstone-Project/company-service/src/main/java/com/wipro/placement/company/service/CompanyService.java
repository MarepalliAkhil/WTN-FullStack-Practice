package com.wipro.placement.company.service;

import com.wipro.placement.company.dto.CompanyRequest;
import com.wipro.placement.company.entity.Company;
import com.wipro.placement.company.exception.Errors;
import com.wipro.placement.company.repository.CompanyRepository;
import com.wipro.placement.company.repository.DriveRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CompanyService {

    private final CompanyRepository repository;
    private final DriveRepository driveRepository;

    public CompanyService(CompanyRepository repository, DriveRepository driveRepository) {
        this.repository = repository;
        this.driveRepository = driveRepository;
    }

    public List<Company> getAll() {
        return repository.findAllByOrderByNameAsc();
    }

    public Company getById(int id) {
        return repository.findById(id).orElseThrow(() -> Errors.notFound("Company not found with id " + id));
    }

    @Transactional
    public Company add(CompanyRequest r) {
        if (repository.existsByNameIgnoreCase(r.name().trim())) {
            throw Errors.conflict("Company " + r.name().trim() + " already exists");
        }
        return repository.save(new Company(r.name().trim(), blankToNull(r.industry()), blankToNull(r.website()),
                blankToNull(r.location()), blankToNull(r.description())));
    }

    // The company of a drive: the one typed by the admin (found by name, any case), created when it is new.
    // Without a name, the existing company id is used.
    @Transactional
    public Company forDrive(String name, Integer companyId) {
        String n = blankToNull(name);
        if (n != null) {
            String clean = n.replaceAll("\\s+", " ");
            return repository.findFirstByNameIgnoreCase(clean)
                    .orElseGet(() -> repository.save(new Company(clean, null, null, null, null)));
        }
        if (companyId == null) {
            throw Errors.badRequest("Company name is required");
        }
        return getById(companyId);
    }

    @Transactional
    public Company update(int id, CompanyRequest r) {
        Company c = getById(id);
        if (repository.existsByNameIgnoreCaseAndCompanyIdNot(r.name().trim(), id)) {
            throw Errors.conflict("Company " + r.name().trim() + " already exists");
        }
        c.setName(r.name().trim());
        c.setIndustry(blankToNull(r.industry()));
        c.setWebsite(blankToNull(r.website()));
        c.setLocation(blankToNull(r.location()));
        c.setDescription(blankToNull(r.description()));
        return repository.save(c);
    }

    @Transactional
    public void delete(int id) {
        getById(id);
        if (driveRepository.existsByCompanyCompanyId(id)) {
            throw Errors.conflict("This company has placement drives: delete or complete them first");
        }
        repository.deleteById(id);
    }

    static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
