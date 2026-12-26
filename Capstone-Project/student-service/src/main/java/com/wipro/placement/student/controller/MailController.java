package com.wipro.placement.student.controller;

import com.wipro.placement.student.dto.MailCampaignView;
import com.wipro.placement.student.dto.MailLogView;
import com.wipro.placement.student.dto.MailPreview;
import com.wipro.placement.student.dto.MailRequest;
import com.wipro.placement.student.dto.MailSendResult;
import com.wipro.placement.student.dto.MailStatusView;
import com.wipro.placement.student.dto.MailTestResult;
import com.wipro.placement.student.security.AuthUser;
import com.wipro.placement.student.service.AdminMailService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "E-mails", description = "E-mails from the ADMIN to candidates and recruiters, and the log of every e-mail (ADMIN only)")
@RestController
@RequestMapping("/mail")
public class MailController {

    private final AdminMailService service;

    public MailController(AdminMailService service) {
        this.service = service;
    }

    @Operation(summary = "Is e-mail working? (sender, server, counts)")
    @GetMapping("/status")
    public MailStatusView status() {
        return service.status();
    }

    @Operation(summary = "Who would get this e-mail (nothing is sent)")
    @PostMapping("/preview")
    public MailPreview preview(@Valid @RequestBody MailRequest request) {
        return service.preview(request);
    }

    @Operation(summary = "Send an e-mail to a group of students or to the faculty / recruiters")
    @PostMapping("/send")
    public ResponseEntity<MailSendResult> send(@Valid @RequestBody MailRequest request,
                                               @AuthenticationPrincipal AuthUser admin) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.send(request, admin));
    }

    @Operation(summary = "Send one test e-mail now (to the admin, or to ?to=) and get Gmail's answer")
    @PostMapping("/test")
    public MailTestResult test(@RequestParam(required = false) String to, @AuthenticationPrincipal AuthUser admin) {
        return service.test(to, admin);
    }

    @Operation(summary = "The admin's e-mails, newest first, with how many were sent / failed")
    @GetMapping("/campaigns")
    public List<MailCampaignView> campaigns() {
        return service.campaigns();
    }

    @Operation(summary = "Every e-mail with its result, newest first (filter by address or by campaign)")
    @GetMapping("/log")
    public List<MailLogView> log(@RequestParam(required = false) String to,
                                 @RequestParam(required = false) Integer campaignId,
                                 @RequestParam(defaultValue = "100") int limit) {
        return service.log(to, campaignId, limit);
    }
}
