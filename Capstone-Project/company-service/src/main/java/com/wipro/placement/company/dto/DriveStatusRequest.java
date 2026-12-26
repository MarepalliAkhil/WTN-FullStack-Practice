package com.wipro.placement.company.dto;

import com.wipro.placement.company.entity.DriveStatus;
import jakarta.validation.constraints.NotNull;

public record DriveStatusRequest(@NotNull(message = "Status is required") DriveStatus status) {
}
