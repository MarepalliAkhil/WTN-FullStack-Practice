package com.wipro.placement.company.controller;

import com.wipro.placement.company.dto.CompanyRequest;
import com.wipro.placement.company.entity.Company;
import com.wipro.placement.company.service.CompanyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Companies", description = "Recruiting companies")
@RestController
@RequestMapping("/companies")
public class CompanyController {

    private final CompanyService service;

    public CompanyController(CompanyService service) {
        this.service = service;
    }

    @Operation(summary = "All companies (any logged-in user)")
    @GetMapping
    public List<Company> getAll() {
        return service.getAll();
    }

    @Operation(summary = "One company")
    @GetMapping("/{id}")
    public Company getById(@PathVariable int id) {
        return service.getById(id);
    }

    @Operation(summary = "Add a company (ADMIN)")
    @PostMapping
    public ResponseEntity<Company> add(@Valid @RequestBody CompanyRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.add(request));
    }

    @Operation(summary = "Update a company (ADMIN)")
    @PutMapping("/{id}")
    public Company update(@PathVariable int id, @Valid @RequestBody CompanyRequest request) {
        return service.update(id, request);
    }

    @Operation(summary = "Delete a company that has no drives (ADMIN)")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable int id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
