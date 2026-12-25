package com.wipro.placement.student.event;

import java.time.LocalDate;
import java.time.LocalDateTime;

// Received from Application Service (topic application-status-changed).
// newStatus: APPLIED, IN_PROCESS (moved to round roundNo), SELECTED (offer), REJECTED, WITHDRAWN,
// OFFER_ACCEPTED or OFFER_DECLINED
public record ApplicationStatusChangedEvent(Integer applicationId, Integer studentId, Integer driveId,
                                            String companyName, String jobRole, String oldStatus, String newStatus,
                                            Integer roundNo, String roundName, Integer totalRounds,
                                            LocalDate roundDate, String venue, Double packageLpa,
                                            String resumeTitle, String remarks, String changedBy,
                                            LocalDateTime changedAt) {
}
