package com.wipro.placement.application.dto;

import java.util.List;

// The eligibility checklist of one drive for the logged-in student
public record EligibilityView(Integer driveId, boolean eligible, List<EligibilityCheck> checks,
                              Integer applicationId, String applicationStage) {
}
