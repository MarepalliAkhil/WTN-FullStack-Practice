package com.wipro.monolith.marks;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

public record MarksRequest(
        @NotNull Integer studentId,
        @NotNull Integer courseId,
        @NotNull @DecimalMin("0") @DecimalMax("100") Double score) {
}
