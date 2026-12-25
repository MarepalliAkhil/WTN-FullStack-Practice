package com.wipro.placement.student.controller;

import com.wipro.placement.student.dto.EligibleDrivesResponse;
import com.wipro.placement.student.dto.ProfileRequest;
import com.wipro.placement.student.dto.StudentStats;
import com.wipro.placement.student.dto.VerificationRequest;
import com.wipro.placement.student.entity.Branch;
import com.wipro.placement.student.entity.Student;
import com.wipro.placement.student.entity.VerificationStatus;
import com.wipro.placement.student.security.AuthUser;
import com.wipro.placement.student.service.EligibleDrivesService;
import com.wipro.placement.student.service.StudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Students", description = "Student placement profiles and verification")
@RestController
@RequestMapping("/students")
public class StudentController {

    private final StudentService service;
    private final EligibleDrivesService eligibleDrivesService;

    public StudentController(StudentService service, EligibleDrivesService eligibleDrivesService) {
        this.service = service;
        this.eligibleDrivesService = eligibleDrivesService;
    }

    @Operation(summary = "List students, optionally by branch and verification status (ADMIN, FACULTY)")
    @GetMapping
    public List<Student> search(@RequestParam(required = false) Branch branch,
                                @RequestParam(required = false) VerificationStatus verificationStatus) {
        return service.search(branch, verificationStatus);
    }

    @Operation(summary = "Counts by verification status (ADMIN, FACULTY)")
    @GetMapping("/stats")
    public StudentStats stats() {
        return service.stats();
    }

    @Operation(summary = "My profile (STUDENT)")
    @GetMapping("/me")
    public Student me(@AuthenticationPrincipal AuthUser user) {
        return service.getById(user.getStudentId());
    }

    @Operation(summary = "Update my profile (STUDENT). Academic changes need verification again")
    @PutMapping("/me")
    public Student updateMe(@AuthenticationPrincipal AuthUser user, @Valid @RequestBody ProfileRequest request) {
        return service.updateProfile(user.getStudentId(), request);
    }

    @Operation(summary = "Open drives I am eligible for (STUDENT; Feign call to Company Service with a circuit breaker)")
    @GetMapping("/me/eligible-drives")
    public EligibleDrivesResponse myEligibleDrives(@AuthenticationPrincipal AuthUser user) {
        return eligibleDrivesService.eligibleDrives(service.getById(user.getStudentId()));
    }

    @Operation(summary = "One student (ADMIN, FACULTY, or the student himself)")
    @GetMapping("/{id}")
    public Student getById(@PathVariable int id, @AuthenticationPrincipal AuthUser user) {
        if (!user.canSeeStudent(id)) {
            throw new AccessDeniedException("Students can only see their own profile");
        }
        return service.getById(id);
    }

    @Operation(summary = "Verify or reject a profile (ADMIN, FACULTY); the student is notified")
    @PutMapping("/{id}/verification")
    public Student verify(@PathVariable int id, @Valid @RequestBody VerificationRequest request) {
        return service.verify(id, request);
    }

    @Operation(summary = "Delete a student and the login (ADMIN); Application Service is told through Kafka")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable int id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
