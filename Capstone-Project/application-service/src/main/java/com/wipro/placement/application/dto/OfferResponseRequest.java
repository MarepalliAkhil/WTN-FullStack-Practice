package com.wipro.placement.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

// The student's answer to an offer
public record OfferResponseRequest(@Schema(example = "true") @NotNull(message = "Accept is required") Boolean accept) {
}
