package com.wipro.placement.application.dto;

import com.wipro.placement.application.client.DriveDto;

import java.util.List;

// The student's job feed: every OPEN drive with "eligible / not eligible" and "already applied".
// available = false when Company Service is down (circuit breaker fallback).
public record FeedResponse(boolean available, String message, List<Item> items) {

    public record Item(DriveDto drive, boolean eligible, List<EligibilityCheck> checks, Integer applicationId,
                       String applicationStage) {
    }
}
