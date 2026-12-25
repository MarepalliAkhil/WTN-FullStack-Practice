package com.wipro.monolith.student;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record StudentRequest(
        @NotBlank String studentName,
        @NotBlank @Email String email,
        @NotNull Integer departmentId) {
}
