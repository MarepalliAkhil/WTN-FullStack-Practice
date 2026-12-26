package com.wipro.placement.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;

// Optional remarks for "move to next round" or "reject"
public record ActionRequest(
        @Schema(example = "Cleared the online test")
        @Size(max = 300, message = "Remarks must be at most 300 characters") String remarks) {
}
