package com.wipro.placement.student.controller;

import com.wipro.placement.student.dto.CreateUserRequest;
import com.wipro.placement.student.dto.UserView;
import com.wipro.placement.student.dto.DemoLoginResult;
import com.wipro.placement.student.service.DemoLoginService;
import com.wipro.placement.student.security.AuthUser;
import com.wipro.placement.student.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Users", description = "Login accounts (ADMIN only)")
@RestController
@RequestMapping("/users")
public class UserController {

    private final AuthService authService;
    private final DemoLoginService demoLoginService;

    public UserController(AuthService authService, DemoLoginService demoLoginService) {
        this.authService = authService;
        this.demoLoginService = demoLoginService;
    }

    @Operation(summary = "Create logins for the demo students and recruiters (@example.com) with DEMO_PASSWORD")
    @PostMapping("/demo-logins")
    public DemoLoginResult demoLogins() {
        return demoLoginService.createLogins();
    }

    @Operation(summary = "All login accounts (never the password hash)")
    @GetMapping
    public List<UserView> all() {
        return authService.allUsers();
    }

    @Operation(summary = "Create a FACULTY or ADMIN account")
    @PostMapping
    public ResponseEntity<UserView> create(@Valid @RequestBody CreateUserRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.createStaffUser(request));
    }

    @Operation(summary = "Delete a FACULTY or ADMIN account")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable int id, @AuthenticationPrincipal AuthUser current) {
        authService.deleteUser(id, current);
        return ResponseEntity.noContent().build();
    }
}
