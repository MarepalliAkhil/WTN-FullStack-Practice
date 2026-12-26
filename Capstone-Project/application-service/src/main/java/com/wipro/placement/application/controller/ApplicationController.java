package com.wipro.placement.application.controller;

import com.wipro.placement.application.dto.ActionRequest;
import com.wipro.placement.application.dto.ApplicationView;
import com.wipro.placement.application.dto.ApplyRequest;
import com.wipro.placement.application.dto.BulkActionRequest;
import com.wipro.placement.application.dto.BulkActionResult;
import com.wipro.placement.application.dto.EligibilityView;
import com.wipro.placement.application.dto.FeedResponse;
import com.wipro.placement.application.dto.MyApplicationView;
import com.wipro.placement.application.dto.OfferResponseRequest;
import com.wipro.placement.application.entity.ApplicationHistory;
import com.wipro.placement.application.entity.ApplicationStatus;
import com.wipro.placement.application.security.AuthUser;
import com.wipro.placement.application.service.ApplicationService;
import com.wipro.placement.application.service.ExportService;
import com.wipro.placement.application.service.FeedService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Tag(name = "Applications", description = "Applying to drives, the selection rounds and offers")
@RestController
@RequestMapping("/applications")
public class ApplicationController {

    private final ApplicationService service;
    private final FeedService feedService;
    private final ExportService exportService;

    public ApplicationController(ApplicationService service, FeedService feedService, ExportService exportService) {
        this.service = service;
        this.feedService = feedService;
        this.exportService = exportService;
    }

    // ---------------------------------------------------------------- student

    @Operation(summary = "Apply with a resume and the answers to the company's questions (STUDENT, VERIFIED); "
            + "every eligibility rule is checked")
    @PostMapping
    public ResponseEntity<ApplicationView> apply(@AuthenticationPrincipal AuthUser user,
                                                 @Valid @RequestBody ApplyRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.apply(user, request));
    }

    @Operation(summary = "My applications with history and the drive's rounds (STUDENT; circuit breaker)")
    @GetMapping("/me")
    public List<MyApplicationView> mine(@AuthenticationPrincipal AuthUser user) {
        return service.mine(user);
    }

    @Operation(summary = "Job feed: all OPEN drives tagged eligible / not eligible / applied (STUDENT)")
    @GetMapping("/me/feed")
    public FeedResponse feed(@AuthenticationPrincipal AuthUser user) {
        return feedService.feed(user);
    }

    @Operation(summary = "Eligibility checklist of one drive for me (STUDENT)")
    @GetMapping("/me/eligibility/{driveId}")
    public EligibilityView eligibility(@AuthenticationPrincipal AuthUser user, @PathVariable int driveId) {
        return service.eligibility(user, driveId);
    }

    @Operation(summary = "Withdraw my application before I am shortlisted (STUDENT)")
    @PutMapping("/{id}/withdraw")
    public ApplicationView withdraw(@AuthenticationPrincipal AuthUser user, @PathVariable int id) {
        return service.withdraw(user, id);
    }

    @Operation(summary = "Accept or decline my offer (STUDENT). Accepting marks me as placed")
    @PutMapping("/{id}/offer")
    public ApplicationView respondToOffer(@AuthenticationPrincipal AuthUser user, @PathVariable int id,
                                          @Valid @RequestBody OfferResponseRequest request) {
        return service.respondToOffer(user, id, request.accept());
    }

    // ---------------------------------------------------------------- faculty / recruiter and admin

    @Operation(summary = "Applications, optionally of one drive and/or one status (ADMIN, FACULTY)")
    @GetMapping
    public List<ApplicationView> list(@RequestParam(required = false) Integer driveId,
                                      @RequestParam(required = false) ApplicationStatus status) {
        return service.list(driveId, status);
    }

    @Operation(summary = "One click: move to the next round, or to SELECTED after the last round (ADMIN, FACULTY)")
    @PutMapping("/{id}/advance")
    public ApplicationView advance(@AuthenticationPrincipal AuthUser user, @PathVariable int id,
                                   @Valid @RequestBody(required = false) ActionRequest request) {
        return service.advance(user, id, request == null ? null : request.remarks());
    }

    @Operation(summary = "Reject an application (ADMIN, FACULTY)")
    @PutMapping("/{id}/reject")
    public ApplicationView reject(@AuthenticationPrincipal AuthUser user, @PathVariable int id,
                                  @Valid @RequestBody(required = false) ActionRequest request) {
        return service.reject(user, id, request == null ? null : request.remarks());
    }

    @Operation(summary = "Advance or reject many applications at once (ADMIN, FACULTY)")
    @PostMapping("/bulk")
    public BulkActionResult bulk(@AuthenticationPrincipal AuthUser user,
                                 @Valid @RequestBody BulkActionRequest request) {
        return service.bulk(user, request);
    }

    @Operation(summary = "The applicants of a drive as a CSV file for Excel (ADMIN, FACULTY)")
    @GetMapping(value = "/export", produces = "text/csv")
    public ResponseEntity<byte[]> export(@RequestParam int driveId) {
        return ResponseEntity.ok()
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename("drive-" + driveId + "-applicants.csv").build().toString())
                .body(exportService.csv(driveId).getBytes(StandardCharsets.UTF_8));
    }

    // ---------------------------------------------------------------- both

    @Operation(summary = "One application (ADMIN, FACULTY, or the student who applied)")
    @GetMapping("/{id}")
    public ApplicationView getById(@AuthenticationPrincipal AuthUser user, @PathVariable int id) {
        return service.view(user, id);
    }

    @Operation(summary = "Every move of an application: who, when, from which stage to which "
            + "(ADMIN, FACULTY, or the student who applied)")
    @GetMapping("/{id}/history")
    public List<ApplicationHistory> history(@AuthenticationPrincipal AuthUser user, @PathVariable int id) {
        return service.history(user, id);
    }
}
