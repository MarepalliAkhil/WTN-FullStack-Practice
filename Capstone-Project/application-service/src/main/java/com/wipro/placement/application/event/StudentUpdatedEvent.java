package com.wipro.placement.application.event;

import java.time.LocalDateTime;

public record StudentUpdatedEvent(Integer studentId, String fullName, String rollNumber, String branch,
                                  Integer graduationYear, LocalDateTime updatedAt) {
}
