package com.wipro.marksservice.config;

import com.wipro.marksservice.entity.Marks;
import com.wipro.marksservice.repository.MarksRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

// Adds sample rows on the first run only
@Component
public class SampleDataLoader implements CommandLineRunner {

    private final MarksRepository repository;

    public SampleDataLoader(MarksRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() == 0) {
            repository.saveAll(List.of(
                    new Marks(1, 1, 85.0),
                    new Marks(1, 2, 78.0),
                    new Marks(2, 3, 91.5)));
        }
    }
}
