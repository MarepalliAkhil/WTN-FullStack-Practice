package com.wipro.placement.student.dto;

import com.wipro.placement.student.security.Role;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// ADMIN creates FACULTY (placement coordinator) or ADMIN accounts; students register themselves
public record CreateUserRequest(
        @Schema(example = "recruiter@example.com")
        @NotBlank(message = "Email is required")
        @Email(message = "Email must be valid")
        @Size(max = 100, message = "Email must be at most 100 characters") String email,
        @NotBlank(message = "Password is required")
        @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).{8,64}$",
                message = "Password must be 8-64 characters with at least one letter and one digit") String password,
        @Schema(example = "FACULTY") @NotNull(message = "Role is required") Role role) {
}
