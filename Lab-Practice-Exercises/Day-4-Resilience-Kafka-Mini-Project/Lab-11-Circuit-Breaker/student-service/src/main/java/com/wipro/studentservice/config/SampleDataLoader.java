package com.wipro.studentservice.config;

import com.wipro.studentservice.entity.Student;
import com.wipro.studentservice.repository.StudentRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

// Adds sample rows on the first run only
@Component
public class SampleDataLoader implements CommandLineRunner {

    private final StudentRepository repository;

    public SampleDataLoader(StudentRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() == 0) {
            repository.saveAll(List.of(
                    new Student("Ravi Kumar", "ravi@example.com", "CSE"),
                    new Student("Priya Sharma", "priya@example.com", "ECE"),
                    new Student("Kiran Rao", "kiran@example.com", "CSE")));
        }
    }
}
