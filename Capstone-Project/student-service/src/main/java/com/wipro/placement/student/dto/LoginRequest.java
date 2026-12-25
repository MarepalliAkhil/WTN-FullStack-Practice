package com.wipro.placement.student.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @Schema(example = "akhimarepalli666@gmail.com") @NotBlank(message = "Email is required") String email,
        @NotBlank(message = "Password is required") String password) {
}
