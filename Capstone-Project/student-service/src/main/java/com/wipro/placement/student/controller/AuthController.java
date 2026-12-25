package com.wipro.placement.student.controller;

import com.wipro.placement.student.dto.ChangePasswordRequest;
import com.wipro.placement.student.dto.LoginRequest;
import com.wipro.placement.student.dto.MeResponse;
import com.wipro.placement.student.dto.RegisterRequest;
import com.wipro.placement.student.dto.TokenResponse;
import com.wipro.placement.student.dto.UserView;
import com.wipro.placement.student.security.AuthUser;
import com.wipro.placement.student.security.JwtAuthFilter;
import com.wipro.placement.student.security.JwtService;
import com.wipro.placement.student.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;

@Tag(name = "Authentication", description = "Login with JWT, student registration, logout")
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
    private final JwtService jwtService;
    private final boolean secureCookie;

    public AuthController(AuthService authService, JwtService jwtService,
                          @Value("${app.cookie.secure:false}") boolean secureCookie) {
        this.authService = authService;
        this.jwtService = jwtService;
        this.secureCookie = secureCookie;
    }

    // Browser login (React): the JWT goes into an HttpOnly cookie, so page JavaScript can never read it
    // (protects it from XSS), and SameSite=Strict stops other sites from sending it (protects from CSRF).
    @Operation(summary = "Login for the browser: sets the JWT as an HttpOnly cookie")
    @PostMapping("/login")
    public ResponseEntity<MeResponse> login(@Valid @RequestBody LoginRequest request) {
        AuthUser user = authService.login(request);
        String token = jwtService.generate(user);
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie(token, Duration.ofSeconds(jwtService.validitySeconds())).toString())
                .body(authService.me(user));
    }

    // API login (Postman, Swagger): the token is returned in the body, to be sent as "Authorization: Bearer ..."
    @Operation(summary = "Login for API tools: returns the JWT in the body")
    @PostMapping("/token")
    public TokenResponse token(@Valid @RequestBody LoginRequest request) {
        AuthUser user = authService.login(request);
        return new TokenResponse(jwtService.generate(user), "Bearer", jwtService.validitySeconds(), authService.me(user));
    }

    @Operation(summary = "Student self-registration (profile + STUDENT login); sends student-registered to Kafka")
    @PostMapping("/register")
    public ResponseEntity<UserView> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    @Operation(summary = "Change my password (every logged-in user)")
    @PutMapping("/password")
    public ResponseEntity<Void> changePassword(@AuthenticationPrincipal AuthUser user,
                                               @Valid @RequestBody ChangePasswordRequest request) {
        authService.changePassword(user, request);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Logout: deletes the cookie")
    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, cookie("", Duration.ZERO).toString())
                .build();
    }

    @Operation(summary = "Who is logged in (used by the React app on page load)")
    @GetMapping("/me")
    public MeResponse me(@AuthenticationPrincipal AuthUser user) {
        return authService.me(user);
    }

    private ResponseCookie cookie(String value, Duration maxAge) {
        return ResponseCookie.from(JwtAuthFilter.COOKIE_NAME, value)
                .httpOnly(true)
                .secure(secureCookie)
                .sameSite("Strict")
                .path("/")
                .maxAge(maxAge)
                .build();
    }
}
