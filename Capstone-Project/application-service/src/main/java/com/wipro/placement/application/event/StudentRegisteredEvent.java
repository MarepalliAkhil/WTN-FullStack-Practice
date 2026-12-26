package com.wipro.placement.application.event;

import java.time.LocalDateTime;

public record StudentRegisteredEvent(Integer studentId, String fullName, String rollNumber, String branch,
                                     Integer graduationYear, LocalDateTime registeredAt) {
}
