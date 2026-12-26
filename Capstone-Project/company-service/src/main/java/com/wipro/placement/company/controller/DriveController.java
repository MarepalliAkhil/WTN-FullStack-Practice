package com.wipro.placement.company.controller;

import com.wipro.placement.company.dto.DriveRequest;
import com.wipro.placement.company.dto.DriveResponse;
import com.wipro.placement.company.dto.DriveStatusRequest;
import com.wipro.placement.company.entity.Branch;
import com.wipro.placement.company.entity.DriveStatus;
import com.wipro.placement.company.entity.JobType;
import com.wipro.placement.company.entity.WorkMode;
import com.wipro.placement.company.service.DriveFilter;
import com.wipro.placement.company.service.DriveService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Placement drives", description = "Drives with eligibility rules")
@RestController
@RequestMapping("/drives")
public class DriveController {

    private final DriveService service;

    public DriveController(DriveService service) {
        this.service = service;
    }

    @Operation(summary = "All drives. Optional filters: status, companyId, jobType, workMode, minPackage (LPA), "
            + "location, q (search in role, company and skills)")
    @GetMapping
    public List<DriveResponse> getAll(@RequestParam(required = false) DriveStatus status,
                                      @RequestParam(required = false) Integer companyId,
                                      @RequestParam(required = false) JobType jobType,
                                      @RequestParam(required = false) WorkMode workMode,
                                      @RequestParam(required = false) Double minPackage,
                                      @RequestParam(required = false) String location,
                                      @RequestParam(required = false) String q) {
        return service.search(new DriveFilter(status, companyId, jobType, workMode, minPackage, location, q));
    }

    @Operation(summary = "Open drives matching a student's details (used by Student Service)")
    @GetMapping("/eligible")
    public List<DriveResponse> eligible(@RequestParam Branch branch, @RequestParam double cgpa,
                                        @RequestParam int backlogs, @RequestParam int graduationYear,
                                        @RequestParam(required = false) Double tenthPercent,
                                        @RequestParam(required = false) Double twelfthPercent) {
        return service.eligible(branch, cgpa, backlogs, graduationYear, tenthPercent, twelfthPercent);
    }

    @Operation(summary = "One drive with its eligibility rules")
    @GetMapping("/{id}")
    public DriveResponse getById(@PathVariable int id) {
        return service.getById(id);
    }

    @Operation(summary = "Create a drive, DRAFT or OPEN (ADMIN). OPEN notifies eligible students through Kafka")
    @PostMapping
    public ResponseEntity<DriveResponse> create(@Valid @RequestBody DriveRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @Operation(summary = "Update a drive (ADMIN)")
    @PutMapping("/{id}")
    public DriveResponse update(@PathVariable int id, @Valid @RequestBody DriveRequest request) {
        return service.update(id, request);
    }

    @Operation(summary = "Change the status: DRAFT->OPEN, OPEN->CLOSED, CLOSED->OPEN or COMPLETED (ADMIN)")
    @PutMapping("/{id}/status")
    public DriveResponse changeStatus(@PathVariable int id, @Valid @RequestBody DriveStatusRequest request) {
        return service.changeStatus(id, request.status());
    }

    @Operation(summary = "Delete a DRAFT drive (ADMIN)")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable int id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
