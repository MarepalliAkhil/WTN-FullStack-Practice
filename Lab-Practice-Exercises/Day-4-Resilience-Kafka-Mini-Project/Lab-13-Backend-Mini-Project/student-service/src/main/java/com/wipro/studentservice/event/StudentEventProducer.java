package com.wipro.studentservice.event;

import com.wipro.studentservice.entity.Student;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

// Exercises 3 and 4 (Day 12): the Kafka PRODUCER. Sends a StudentRegisteredEvent for each new student.
@Component
public class StudentEventProducer {

    private static final Logger log = LoggerFactory.getLogger(StudentEventProducer.class);

    private final KafkaTemplate<String, StudentRegisteredEvent> kafkaTemplate;
    private final String topic;

    public StudentEventProducer(KafkaTemplate<String, StudentRegisteredEvent> kafkaTemplate,
                                @Value("${app.kafka.topic}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    public void studentRegistered(Student s) {
        StudentRegisteredEvent event = new StudentRegisteredEvent(s.getStudentId(), s.getStudentName(),
                s.getEmail(), s.getDepartment(), LocalDateTime.now());
        try {
            // key = student id, so all events of one student go to the same partition (kept in order)
            kafkaTemplate.send(topic, String.valueOf(s.getStudentId()), event)
                    .whenComplete((result, error) -> {
                        if (error != null) {
                            log.error("Could not send event for student {}: {}", s.getStudentId(), error.getMessage());
                        } else {
                            log.info("Sent StudentRegisteredEvent for student {} to {} partition {} offset {}",
                                    s.getStudentId(), topic, result.getRecordMetadata().partition(),
                                    result.getRecordMetadata().offset());
                        }
                    });
        } catch (Exception e) {
            // Kafka is not reachable: the student is already saved, so only log it.
            // (A production system would store the event and resend it later - the "outbox" pattern.)
            log.error("Kafka is not available, event for student {} was not sent: {}", s.getStudentId(), e.getMessage());
        }
    }
}
