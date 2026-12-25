package com.wipro.placement.student.event;

import com.wipro.placement.student.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

// Kafka CONSUMERS of Student Service: turn events from the other services into student notifications
@Component
public class PlacementEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(PlacementEventConsumer.class);

    private final NotificationService notificationService;

    public PlacementEventConsumer(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @KafkaListener(topics = Topics.DRIVE_PUBLISHED,
            properties = "spring.json.value.default.type=com.wipro.placement.student.event.DrivePublishedEvent")
    public void onDrivePublished(DrivePublishedEvent event) {
        int count = notificationService.notifyEligibleStudents(event);
        log.info("drive-published: drive {} ({} - {}) -> {} eligible students notified",
                event.driveId(), event.companyName(), event.jobRole(), count);
    }

    @KafkaListener(topics = Topics.APPLICATION_STATUS_CHANGED,
            properties = "spring.json.value.default.type=com.wipro.placement.student.event.ApplicationStatusChangedEvent")
    public void onApplicationStatusChanged(ApplicationStatusChangedEvent event) {
        log.info("application-status-changed: application {} of student {} -> {}",
                event.applicationId(), event.studentId(), event.newStatus());
        notificationService.notifyStatusChange(event);
    }
}
