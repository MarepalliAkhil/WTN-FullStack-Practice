package com.wipro.placement.application.event;

import java.time.LocalDate;
import java.time.LocalDateTime;

// Sent to "application-status-changed"; Student Service turns it into a notification and an e-mail.
// newStatus: APPLIED, IN_PROCESS (moved to round roundNo), SELECTED (offer), REJECTED, WITHDRAWN,
// OFFER_ACCEPTED or OFFER_DECLINED
public record ApplicationStatusChangedEvent(Integer applicationId, Integer studentId, Integer driveId,
                                            String companyName, String jobRole, String oldStatus, String newStatus,
                                            Integer roundNo, String roundName, Integer totalRounds,
                                            LocalDate roundDate, String venue, Double packageLpa,
                                            String resumeTitle, String remarks, String changedBy,
                                            LocalDateTime changedAt) {
}
