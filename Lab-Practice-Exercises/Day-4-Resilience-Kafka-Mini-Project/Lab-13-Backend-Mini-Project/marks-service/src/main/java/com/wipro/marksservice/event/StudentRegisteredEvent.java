package com.wipro.marksservice.event;

import java.time.LocalDateTime;

// Same JSON shape as the event Student Service sends
public record StudentRegisteredEvent(Integer studentId, String studentName, String email,
                                     String department, LocalDateTime registeredAt) {
}
