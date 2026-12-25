package com.wipro.placement.student.dto;

import java.util.List;

// serviceAvailable = false when Company Service could not be reached (circuit breaker fallback)
public record EligibleDrivesResponse(boolean serviceAvailable, boolean profileVerified, String message,
                                     List<DriveDto> drives) {
}
