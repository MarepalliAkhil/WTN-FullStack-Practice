package com.wipro.placement.application.event;

import java.time.LocalDateTime;

public record StudentDeletedEvent(Integer studentId, LocalDateTime deletedAt) {
}
