package com.wipro.studentservice.event;

import java.time.LocalDateTime;

// The message sent to the "student-events" topic when a student registers (sent as JSON)
public record StudentRegisteredEvent(Integer studentId, String studentName, String email,
                                     String department, LocalDateTime registeredAt) {
}
