package com.wipro.placement.student.controller;

import com.wipro.placement.student.entity.Notification;
import com.wipro.placement.student.security.AuthUser;
import com.wipro.placement.student.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@Tag(name = "Notifications", description = "The logged-in student's notifications (created from Kafka events)")
@RestController
@RequestMapping("/notifications")
public class NotificationController {

    private final NotificationService service;

    public NotificationController(NotificationService service) {
        this.service = service;
    }

    @Operation(summary = "My notifications, newest first")
    @GetMapping("/me")
    public List<Notification> mine(@AuthenticationPrincipal AuthUser user) {
        return service.forStudent(user.getStudentId());
    }

    @Operation(summary = "Mark one of my notifications as read")
    @PutMapping("/{id}/read")
    public Notification markRead(@PathVariable int id, @AuthenticationPrincipal AuthUser user) {
        return service.markRead(id, user.getStudentId());
    }

    @Operation(summary = "Mark all my notifications as read")
    @PutMapping("/me/read-all")
    public Map<String, Integer> markAllRead(@AuthenticationPrincipal AuthUser user) {
        return Map.of("updated", service.markAllRead(user.getStudentId()));
    }
}
