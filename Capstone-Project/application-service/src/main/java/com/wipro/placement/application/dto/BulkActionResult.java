package com.wipro.placement.application.dto;

import java.util.List;

// What a bulk action did: the applications moved, and the ones that could not be moved with the reason
public record BulkActionResult(List<Integer> done, List<Failure> failed) {

    public record Failure(Integer applicationId, String reason) {
    }
}
