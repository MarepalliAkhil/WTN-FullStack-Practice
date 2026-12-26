package com.wipro.placement.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

// One click for many candidates: ADVANCE (move each to the next round / offer) or REJECT
public record BulkActionRequest(
        @Schema(example = "[1, 2, 3]")
        @NotEmpty(message = "Select at least one application")
        @Size(max = 500, message = "At most 500 applications at once") List<Integer> applicationIds,
        @Schema(example = "ADVANCE") @NotNull(message = "Action is required") Action action,
        @Size(max = 300, message = "Remarks must be at most 300 characters") String remarks) {

    public enum Action {
        ADVANCE, REJECT
    }
}
