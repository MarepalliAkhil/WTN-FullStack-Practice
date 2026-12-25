package com.wipro.placement.student.dto;

import com.wipro.placement.student.entity.VerificationStatus;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record VerificationRequest(
        @Schema(example = "VERIFIED") @NotNull(message = "Status is required") VerificationStatus status,
        @Schema(example = "CGPA checked with the marks memo")
        @Size(max = 300, message = "Remarks must be at most 300 characters") String remarks) {

    @JsonIgnore
    @AssertTrue(message = "Status must be VERIFIED or REJECTED")
    public boolean isStatusAllowed() {
        return status == null || status != VerificationStatus.PENDING;
    }

    @JsonIgnore
    @AssertTrue(message = "Remarks are required when a profile is rejected")
    public boolean isRemarksGiven() {
        return status != VerificationStatus.REJECTED || (remarks != null && !remarks.isBlank());
    }
}
