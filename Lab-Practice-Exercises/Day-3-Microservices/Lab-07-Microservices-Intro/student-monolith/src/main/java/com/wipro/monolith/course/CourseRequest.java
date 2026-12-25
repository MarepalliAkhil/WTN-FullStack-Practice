package com.wipro.monolith.course;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CourseRequest(
        @NotBlank String courseName,
        @Min(1) @Max(6) int credits,
        @NotNull Integer departmentId) {
}
