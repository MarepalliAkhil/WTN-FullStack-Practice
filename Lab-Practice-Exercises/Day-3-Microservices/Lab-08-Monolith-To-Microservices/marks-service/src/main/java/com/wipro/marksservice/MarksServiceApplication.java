package com.wipro.marksservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// An independent Spring Boot application: its own project, port 8083 and database marks_service_db
@SpringBootApplication
public class MarksServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(MarksServiceApplication.class, args);
    }
}
