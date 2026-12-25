package com.wipro.placement.student.event;

import java.time.LocalDateTime;

public record StudentDeletedEvent(Integer studentId, LocalDateTime deletedAt) {
}
