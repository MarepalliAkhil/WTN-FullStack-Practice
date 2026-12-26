package com.wipro.placement.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

// Apply to a drive: the resume to send (chosen from "my resumes" or just uploaded) and the answers
// to the company's questions
public record ApplyRequest(
        @Schema(example = "1") @NotNull(message = "Drive is required") Integer driveId,
        @Schema(example = "3") Integer resumeId,
        @Size(max = 15, message = "At most 15 answers") List<@Valid AnswerRequest> answers) {

    public record AnswerRequest(
            @Schema(example = "1") @NotNull(message = "Question is required") Integer questionId,
            @Schema(example = "Yes")
            @Size(max = 1000, message = "An answer must be at most 1000 characters") String answer) {
    }
}
