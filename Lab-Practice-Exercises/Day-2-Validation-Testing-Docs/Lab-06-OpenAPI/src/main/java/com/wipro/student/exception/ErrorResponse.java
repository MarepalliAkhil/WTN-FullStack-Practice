package com.wipro.student.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.Map;

// The same JSON shape is returned for every error
@Schema(description = "Error returned for 400, 404, 409 and 500 responses")
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponse(
        @Schema(example = "2026-12-19T14:13:14") LocalDateTime timestamp,
        @Schema(example = "404") int status,
        @Schema(example = "Not Found") String error,
        @Schema(example = "Student not found with id 99") String message,
        @Schema(example = "/students/99") String path,
        @Schema(description = "Only for validation errors: field name -> message") Map<String, String> fieldErrors) {
}
