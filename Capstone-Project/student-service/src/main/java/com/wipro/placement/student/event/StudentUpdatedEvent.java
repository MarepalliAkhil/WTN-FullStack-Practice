package com.wipro.placement.student.event;

import java.time.LocalDateTime;

public record StudentUpdatedEvent(Integer studentId, String fullName, String rollNumber, String branch,
                                  Integer graduationYear, LocalDateTime updatedAt) {
}
