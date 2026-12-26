package com.wipro.placement.application.event;

import com.wipro.placement.application.service.PlacementRecordService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

// Kafka CONSUMERS: keep the placement records in step with Student Service
@Component
public class StudentEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(StudentEventConsumer.class);

    private final PlacementRecordService service;

    public StudentEventConsumer(PlacementRecordService service) {
        this.service = service;
    }

    @KafkaListener(topics = Topics.STUDENT_REGISTERED,
            properties = "spring.json.value.default.type=com.wipro.placement.application.event.StudentRegisteredEvent")
    public void onRegistered(StudentRegisteredEvent e) {
        log.info("student-registered: {} ({}, {})", e.studentId(), e.rollNumber(), e.branch());
        service.onRegistered(e);
    }

    @KafkaListener(topics = Topics.STUDENT_UPDATED,
            properties = "spring.json.value.default.type=com.wipro.placement.application.event.StudentUpdatedEvent")
    public void onUpdated(StudentUpdatedEvent e) {
        log.info("student-updated: {}", e.studentId());
        service.onUpdated(e);
    }

    @KafkaListener(topics = Topics.STUDENT_DELETED,
            properties = "spring.json.value.default.type=com.wipro.placement.application.event.StudentDeletedEvent")
    public void onDeleted(StudentDeletedEvent e) {
        log.info("student-deleted: {}", e.studentId());
        service.onDeleted(e.studentId());
    }
}
