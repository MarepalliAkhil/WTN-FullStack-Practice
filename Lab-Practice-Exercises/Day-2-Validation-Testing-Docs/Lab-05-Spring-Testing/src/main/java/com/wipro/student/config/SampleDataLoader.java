package com.wipro.student.config;

import com.wipro.student.entity.Student;
import com.wipro.student.repository.StudentRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

// Adds 5 sample students the first time the application runs (when the table is empty)
@Component
public class SampleDataLoader implements CommandLineRunner {

    private final StudentRepository studentRepository;

    public SampleDataLoader(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Override
    public void run(String... args) {
        if (studentRepository.count() > 0) {
            return;
        }
        studentRepository.saveAll(List.of(
                new Student("Ravi Kumar", "CSE", "ravi@example.com", 85.0),
                new Student("Priya Sharma", "ECE", "priya@example.com", 91.5),
                new Student("Kiran Rao", "CSE", "kiran@example.com", 72.0),
                new Student("Sneha Reddy", "IT", "sneha@example.com", 64.0),
                new Student("Arjun Varma", "ECE", "arjun@example.com", 88.0)));
    }
}
