package com.wipro.placement.company.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CompanyRequest(
        @Schema(example = "Infosys")
        @NotBlank(message = "Company name is required")
        @Size(max = 80, message = "Company name must be at most 80 characters") String name,
        @Schema(example = "IT Services")
        @Size(max = 60, message = "Industry must be at most 60 characters") String industry,
        @Schema(example = "https://www.infosys.com")
        @Pattern(regexp = "^$|^https?://\\S+$", message = "Website must start with http:// or https://")
        @Size(max = 200, message = "Website must be at most 200 characters") String website,
        @Schema(example = "Bengaluru")
        @Size(max = 60, message = "Location must be at most 60 characters") String location,
        @Size(max = 1000, message = "Description must be at most 1000 characters") String description) {
}
