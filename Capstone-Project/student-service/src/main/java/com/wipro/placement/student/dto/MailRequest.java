package com.wipro.placement.student.dto;

import com.wipro.placement.student.entity.Branch;
import com.wipro.placement.student.entity.VerificationStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

// An e-mail written by the ADMIN.
//   STUDENTS ........ students, optionally only one verification status, some branches, one graduation year
//   CHOSEN_STUDENTS . the students in studentIds (chosen in the list, or the applicants of a drive)
//   STAFF ........... every FACULTY / RECRUITER and ADMIN account
public record MailRequest(
        @Schema(example = "STUDENTS") @NotNull(message = "Choose who gets the e-mail") Audience audience,
        @Schema(example = "VERIFIED") VerificationStatus verificationStatus,
        List<Branch> branches,
        Integer graduationYear,
        List<Integer> studentIds,
        @Schema(example = "Pre-placement talk on Monday")
        @NotBlank(message = "Subject is required")
        @Size(max = 150, message = "Subject must be at most 150 characters") String subject,
        @Schema(example = "Dear students,\n\nWipro holds a pre-placement talk on Monday at 10:00 in the seminar hall.")
        @NotBlank(message = "Message is required")
        @Size(max = 5000, message = "Message must be at most 5000 characters") String message,
        // also show the message on the students' dashboards (notifications)
        boolean alsoNotify,
        // how the screen described the group, e.g. "Applicants of Wipro - Project Engineer"
        @Size(max = 200, message = "Description must be at most 200 characters") String audienceLabel) {

    public enum Audience {
        STUDENTS, CHOSEN_STUDENTS, STAFF
    }
}
