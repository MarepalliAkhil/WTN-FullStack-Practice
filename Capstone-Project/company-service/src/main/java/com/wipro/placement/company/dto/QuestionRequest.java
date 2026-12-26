package com.wipro.placement.company.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.wipro.placement.company.entity.QuestionType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

// A question of the application form. CHOICE questions need at least two options.
public record QuestionRequest(
        @Schema(example = "Are you open to relocating to any city?")
        @NotBlank(message = "Question text is required")
        @Size(max = 300, message = "Question must be at most 300 characters") String text,
        @Schema(example = "YES_NO") @NotNull(message = "Question type is required") QuestionType type,
        @Schema(example = "[\"Bengaluru\", \"Hyderabad\", \"Any\"]") List<String> options,
        @Schema(example = "true") boolean required) {

    @JsonIgnore
    @AssertTrue(message = "A CHOICE question needs at least two options")
    public boolean isOptionsValid() {
        if (type != QuestionType.CHOICE) {
            return true;
        }
        return options != null && options.stream().filter(o -> o != null && !o.isBlank()).count() >= 2;
    }
}
