package com.wipro.marksservice.event;

import com.wipro.marksservice.entity.MarksSheet;
import com.wipro.marksservice.repository.MarksSheetRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

// Exercises 5, 6 and 7 (Day 12): the Kafka CONSUMER inside Marks Service.
// Workflow: Student Registration -> Producer -> student-events -> THIS Consumer -> Marks Service
@Component
public class StudentEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(StudentEventConsumer.class);

    private final MarksSheetRepository marksSheetRepository;

    public StudentEventConsumer(MarksSheetRepository marksSheetRepository) {
        this.marksSheetRepository = marksSheetRepository;
    }

    @KafkaListener(topics = "${app.kafka.topic}", groupId = "marks-service")
    public void onStudentRegistered(StudentRegisteredEvent event) {
        // Exercise 6: receive and display the event
        log.info("Received StudentRegisteredEvent: id={}, name={}, department={}",
                event.studentId(), event.studentName(), event.department());
        // Exercise 7: Marks Service reacts - it opens an (empty) marks sheet for the new student
        marksSheetRepository.save(new MarksSheet(event.studentId(), event.studentName(), event.department(),
                event.registeredAt(), LocalDateTime.now()));
    }
}
