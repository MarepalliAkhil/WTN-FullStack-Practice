package com.wipro.courseservice.config;

import com.wipro.courseservice.entity.Course;
import com.wipro.courseservice.repository.CourseRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

// Adds sample rows on the first run only
@Component
public class SampleDataLoader implements CommandLineRunner {

    private final CourseRepository repository;

    public SampleDataLoader(CourseRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() == 0) {
            repository.saveAll(List.of(
                    new Course("Java", 4, "CSE"),
                    new Course("DBMS", 3, "CSE"),
                    new Course("Networks", 3, "ECE")));
        }
    }
}
