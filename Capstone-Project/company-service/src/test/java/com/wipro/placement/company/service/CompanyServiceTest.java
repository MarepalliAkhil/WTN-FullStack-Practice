package com.wipro.placement.company.service;

import com.wipro.placement.company.dto.CompanyRequest;
import com.wipro.placement.company.entity.Company;
import com.wipro.placement.company.repository.CompanyRepository;
import com.wipro.placement.company.repository.DriveRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CompanyServiceTest {

    @Mock
    private CompanyRepository repository;

    @Mock
    private DriveRepository driveRepository;

    @InjectMocks
    private CompanyService service;

    @Test
    void add_trimsAndStoresBlankAsNull() {
        when(repository.save(any(Company.class))).thenAnswer(i -> i.getArgument(0));

        Company c = service.add(new CompanyRequest("  TCS ", "IT", "", " Chennai ", null));

        assertEquals("TCS", c.getName());
        assertNull(c.getWebsite());
        assertEquals("Chennai", c.getLocation());
    }

    @Test
    void forDrive_typedName_usesTheExistingCompany_anyCase() {
        Company infosys = new Company("Infosys", "IT Services", null, null, null);
        when(repository.findFirstByNameIgnoreCase("infosys")).thenReturn(java.util.Optional.of(infosys));

        assertEquals(infosys, service.forDrive("  infosys ", null));
        org.mockito.Mockito.verify(repository, org.mockito.Mockito.never()).save(any());
    }

    @Test
    void forDrive_newName_createsTheCompany() {
        when(repository.findFirstByNameIgnoreCase("Zoho Corporation")).thenReturn(java.util.Optional.empty());
        when(repository.save(any(Company.class))).thenAnswer(i -> i.getArgument(0));

        Company c = service.forDrive(" Zoho   Corporation ", 5);

        assertEquals("Zoho Corporation", c.getName());
        assertNull(c.getIndustry());
    }

    @Test
    void forDrive_noNameAndNoId_400() {
        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.forDrive(" ", null));
        assertEquals(400, ex.getStatusCode().value());
        assertEquals("Company name is required", ex.getReason());
    }

    @Test
    void add_duplicateName_409() {
        when(repository.existsByNameIgnoreCase("Infosys")).thenReturn(true);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.add(new CompanyRequest("Infosys", null, null, null, null)));

        assertEquals(409, ex.getStatusCode().value());
        verify(repository, never()).save(any());
    }

    @Test
    void delete_companyWithDrives_409() {
        when(repository.findById(1)).thenReturn(Optional.of(new Company("Infosys", null, null, null, null)));
        when(driveRepository.existsByCompanyCompanyId(1)).thenReturn(true);

        assertEquals(409, assertThrows(ResponseStatusException.class, () -> service.delete(1)).getStatusCode().value());
        verify(repository, never()).deleteById(any());
    }

    @Test
    void getById_missing_404() {
        when(repository.findById(9)).thenReturn(Optional.empty());

        assertEquals(404, assertThrows(ResponseStatusException.class, () -> service.getById(9)).getStatusCode().value());
    }
}
