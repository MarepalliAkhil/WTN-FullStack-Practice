package com.wipro.placement.student.controller;

import com.wipro.placement.student.dto.ResumeView;
import com.wipro.placement.student.entity.Resume;
import com.wipro.placement.student.security.AuthUser;
import com.wipro.placement.student.service.ResumeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Tag(name = "Resumes", description = "A student's resumes (PDF, at most 2 MB, at most 5)")
@RestController
public class ResumeController {

    private final ResumeService service;

    public ResumeController(ResumeService service) {
        this.service = service;
    }

    @Operation(summary = "My resumes, the default one first (STUDENT)")
    @GetMapping("/students/me/resumes")
    public List<ResumeView> myResumes(@AuthenticationPrincipal AuthUser user) {
        return service.list(user.getStudentId());
    }

    @Operation(summary = "Upload a resume: multipart form with 'file' (PDF) and optional 'title' (STUDENT)")
    @PostMapping(value = "/students/me/resumes", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ResumeView> upload(@AuthenticationPrincipal AuthUser user,
                                             @RequestParam(value = "file", required = false) MultipartFile file,
                                             @RequestParam(value = "title", required = false) String title) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.upload(user.getStudentId(), title, file));
    }

    @Operation(summary = "One of my resumes, without the file (STUDENT; used by Application Service)")
    @GetMapping("/students/me/resumes/{resumeId}")
    public ResumeView myResume(@AuthenticationPrincipal AuthUser user, @PathVariable int resumeId) {
        return service.get(user.getStudentId(), resumeId);
    }

    @Operation(summary = "Make a resume my default (STUDENT)")
    @PutMapping("/students/me/resumes/{resumeId}/default")
    public ResumeView makeDefault(@AuthenticationPrincipal AuthUser user, @PathVariable int resumeId) {
        return service.makeDefault(user.getStudentId(), resumeId);
    }

    @Operation(summary = "Delete one of my resumes (STUDENT)")
    @DeleteMapping("/students/me/resumes/{resumeId}")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal AuthUser user, @PathVariable int resumeId) {
        service.delete(user.getStudentId(), resumeId);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Open one of my resumes as PDF (STUDENT)")
    @GetMapping("/students/me/resumes/{resumeId}/file")
    public ResponseEntity<byte[]> myFile(@AuthenticationPrincipal AuthUser user, @PathVariable int resumeId) {
        return pdf(service.file(user.getStudentId(), resumeId));
    }

    @Operation(summary = "Open a student's resume as PDF (ADMIN, FACULTY / recruiter)")
    @GetMapping("/students/{studentId}/resumes/{resumeId}/file")
    public ResponseEntity<byte[]> studentFile(@PathVariable int studentId, @PathVariable int resumeId) {
        return pdf(service.file(studentId, resumeId));
    }

    private static ResponseEntity<byte[]> pdf(Resume r) {
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.inline()
                        .filename(r.getFileName()).build().toString())
                .header("X-Content-Type-Options", "nosniff")
                .body(r.getData());
    }
}
