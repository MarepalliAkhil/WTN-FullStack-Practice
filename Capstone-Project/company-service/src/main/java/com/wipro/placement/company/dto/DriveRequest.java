package com.wipro.placement.company.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.wipro.placement.company.entity.Branch;
import com.wipro.placement.company.entity.DriveStatus;
import com.wipro.placement.company.entity.JobType;
import com.wipro.placement.company.entity.WorkMode;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

// Create or update a placement drive. status: DRAFT (default) or OPEN; later changes use PUT /drives/{id}/status
// The company: companyName (typed by the admin; a new company is created when it does not exist yet)
// or companyId (an existing company). One of the two is required.
public record DriveRequest(
        @Schema(example = "1") Integer companyId,
        @Schema(example = "Infosys")
        @Size(max = 80, message = "Company name must be at most 80 characters") String companyName,

        // ---- job details ----
        @Schema(example = "Systems Engineer")
        @NotBlank(message = "Job role is required")
        @Size(max = 80, message = "Job role must be at most 80 characters") String jobRole,
        @Schema(example = "FULL_TIME") @NotNull(message = "Job type is required") JobType jobType,
        @Schema(example = "Bengaluru")
        @Size(max = 80, message = "Job location must be at most 80 characters") String jobLocation,
        @Schema(example = "ON_SITE") WorkMode workMode,
        @Schema(example = "50")
        @Min(value = 1, message = "Openings must be at least 1")
        @Max(value = 10000, message = "Openings must be at most 10000") Integer openings,
        @Schema(example = "2027-07-01") LocalDate joiningDate,
        @Schema(example = "Design, build and test enterprise applications.")
        @Size(max = 4000, message = "Job description must be at most 4000 characters") String description,

        // ---- package ----
        @Schema(example = "6.5")
        @NotNull(message = "Package (CTC) is required")
        @DecimalMin(value = "0.5", message = "Package must be at least 0.5 LPA")
        @DecimalMax(value = "100", message = "Package must be at most 100 LPA") Double packageLpa,
        @Schema(example = "5.5")
        @DecimalMin(value = "0.0", message = "Base salary cannot be negative")
        @DecimalMax(value = "100", message = "Base salary must be at most 100 LPA") Double baseSalaryLpa,
        @Schema(example = "25000")
        @Min(value = 0, message = "Stipend cannot be negative")
        @Max(value = 500000, message = "Stipend must be at most 500000 per month") Integer stipendPerMonth,
        @Schema(example = "50000")
        @Min(value = 0, message = "Joining bonus cannot be negative")
        @Max(value = 10000000, message = "Joining bonus is too large") Integer joiningBonus,
        @Schema(example = "12")
        @Min(value = 0, message = "Bond months cannot be negative")
        @Max(value = 60, message = "Bond must be at most 60 months") Integer bondMonths,

        // ---- eligibility ----
        @Schema(example = "6.5")
        @NotNull(message = "Minimum CGPA is required")
        @DecimalMin(value = "0.0", message = "Minimum CGPA must be between 0 and 10")
        @DecimalMax(value = "10.0", message = "Minimum CGPA must be between 0 and 10") Double minCgpa,
        @Schema(example = "0")
        @NotNull(message = "Maximum backlogs is required")
        @Min(value = 0, message = "Maximum backlogs must be between 0 and 20")
        @Max(value = 20, message = "Maximum backlogs must be between 0 and 20") Integer maxBacklogs,
        @Schema(example = "2027")
        @NotNull(message = "Graduation year is required")
        @Min(value = 2020, message = "Graduation year must be between 2020 and 2035")
        @Max(value = 2035, message = "Graduation year must be between 2020 and 2035") Integer graduationYear,
        @Schema(example = "60")
        @DecimalMin(value = "0.0", message = "Minimum 10th % must be between 0 and 100")
        @DecimalMax(value = "100.0", message = "Minimum 10th % must be between 0 and 100") Double minTenthPercent,
        @Schema(example = "60")
        @DecimalMin(value = "0.0", message = "Minimum 12th % must be between 0 and 100")
        @DecimalMax(value = "100.0", message = "Minimum 12th % must be between 0 and 100") Double minTwelfthPercent,
        @Schema(example = "Java, SQL")
        @Size(max = 300, message = "Skills must be at most 300 characters") String requiredSkills,
        @Schema(example = "false") boolean allowPlacedStudents,
        @Schema(example = "[\"CSE\", \"IT\", \"ECE\"]")
        @NotEmpty(message = "Select at least one branch") Set<Branch> branches,

        // ---- benefits, rounds, application form ----
        @Schema(example = "[\"Health insurance\", \"Relocation support\"]")
        Set<@NotBlank(message = "A benefit cannot be empty")
            @Size(max = 80, message = "A benefit must be at most 80 characters") String> benefits,
        @NotEmpty(message = "Add at least one selection round")
        @Size(max = 10, message = "At most 10 rounds") List<@Valid RoundRequest> rounds,
        @Size(max = 15, message = "At most 15 questions") List<@Valid QuestionRequest> questions,
        @Schema(example = "true") Boolean resumeRequired,

        // ---- dates and status ----
        @Schema(example = "2027-01-10") @NotNull(message = "Last date to apply is required") LocalDate lastDateToApply,
        @Schema(example = "2027-01-20") LocalDate driveDate,
        @Schema(example = "OPEN") DriveStatus status) {

    @JsonIgnore
    @AssertTrue(message = "Drive date must be on or after the last date to apply")
    public boolean isDriveDateValid() {
        return driveDate == null || lastDateToApply == null || !driveDate.isBefore(lastDateToApply);
    }

    @JsonIgnore
    @AssertTrue(message = "Base salary cannot be more than the CTC")
    public boolean isBaseSalaryValid() {
        return baseSalaryLpa == null || packageLpa == null || baseSalaryLpa <= packageLpa;
    }
}
