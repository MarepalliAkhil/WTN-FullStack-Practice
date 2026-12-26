package com.wipro.placement.company.dto;

import com.wipro.placement.company.entity.RoundMode;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

// One round of the selection process. The order of the list is the order of the rounds.
public record RoundRequest(
        @Schema(example = "Technical interview")
        @NotBlank(message = "Round name is required")
        @Size(max = 80, message = "Round name must be at most 80 characters") String name,
        @Schema(example = "OFFLINE") RoundMode mode,
        @Schema(example = "2027-01-22") LocalDate roundDate,
        @Schema(example = "Seminar hall, Block C")
        @Size(max = 120, message = "Venue must be at most 120 characters") String venue) {
}
