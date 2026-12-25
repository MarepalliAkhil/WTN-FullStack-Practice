package com.wipro.placement.student.dto;

import com.wipro.placement.student.entity.Branch;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// Student self-registration: creates the placement profile AND the student's login account
public record RegisterRequest(
        @Schema(example = "2300032442")
        @NotBlank(message = "Roll number is required")
        @Pattern(regexp = "^[A-Za-z0-9]{5,15}$", message = "Roll number must be 5-15 letters or digits") String rollNumber,
        @Schema(example = "Ravi Kumar")
        @NotBlank(message = "Full name is required")
        @Pattern(regexp = "^[A-Za-z][A-Za-z .]{1,59}$", message = "Full name must be 2-60 letters, spaces or dots") String fullName,
        @Schema(example = "9876543210")
        @NotBlank(message = "Phone number is required")
        @Pattern(regexp = "^[6-9][0-9]{9}$", message = "Phone number must be a 10-digit mobile number") String phone,
        @Schema(example = "CSE") @NotNull(message = "Branch is required") Branch branch,
        @Schema(example = "2027")
        @NotNull(message = "Graduation year is required")
        @Min(value = 2020, message = "Graduation year must be between 2020 and 2035")
        @Max(value = 2035, message = "Graduation year must be between 2020 and 2035") Integer graduationYear,
        @Schema(example = "8.4")
        @NotNull(message = "CGPA is required")
        @DecimalMin(value = "0.0", message = "CGPA must be between 0 and 10")
        @DecimalMax(value = "10.0", message = "CGPA must be between 0 and 10") Double cgpa,
        @Schema(example = "0")
        @NotNull(message = "Backlogs is required")
        @Min(value = 0, message = "Backlogs must be between 0 and 50")
        @Max(value = 50, message = "Backlogs must be between 0 and 50") Integer backlogs,
        @Schema(example = "88.5")
        @NotNull(message = "10th percentage is required")
        @DecimalMin(value = "0.0", message = "10th percentage must be between 0 and 100")
        @DecimalMax(value = "100.0", message = "10th percentage must be between 0 and 100") Double tenthPercent,
        @Schema(example = "91.2")
        @NotNull(message = "12th / diploma percentage is required")
        @DecimalMin(value = "0.0", message = "12th / diploma percentage must be between 0 and 100")
        @DecimalMax(value = "100.0", message = "12th / diploma percentage must be between 0 and 100") Double twelfthPercent,
        @Schema(example = "Java, Spring Boot, React, SQL")
        @Size(max = 500, message = "Skills must be at most 500 characters") String skills,
        @Schema(example = "https://ravikumar.dev")
        @Pattern(regexp = "^$|^https?://\\S+$", message = "Portfolio link must start with http:// or https://")
        @Size(max = 300, message = "Portfolio link must be at most 300 characters") String resumeLink,
        @Schema(example = "https://www.linkedin.com/in/ravi-kumar")
        @Pattern(regexp = "^$|^https?://\\S+$", message = "LinkedIn link must start with http:// or https://")
        @Size(max = 200, message = "LinkedIn link must be at most 200 characters") String linkedinUrl,
        @Schema(example = "https://github.com/ravikumar")
        @Pattern(regexp = "^$|^https?://\\S+$", message = "GitHub link must start with http:// or https://")
        @Size(max = 200, message = "GitHub link must be at most 200 characters") String githubUrl,
        @Schema(example = "ravi.kumar@example.com")
        @NotBlank(message = "Email is required")
        @Email(message = "Email must be valid")
        @Size(max = 100, message = "Email must be at most 100 characters") String email,
        @NotBlank(message = "Password is required")
        @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).{8,64}$",
                message = "Password must be 8-64 characters with at least one letter and one digit") String password)
        implements ProfileData {
}
