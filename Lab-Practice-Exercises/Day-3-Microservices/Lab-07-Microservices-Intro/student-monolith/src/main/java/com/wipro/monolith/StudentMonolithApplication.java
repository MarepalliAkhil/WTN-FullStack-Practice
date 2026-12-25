package com.wipro.monolith;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// ONE application, ONE deployable jar, ONE database: the Student, Course, Marks and Department modules
// are packages inside the same project and call each other directly as Java method calls.
@SpringBootApplication
public class StudentMonolithApplication {

    public static void main(String[] args) {
        SpringApplication.run(StudentMonolithApplication.class, args);
    }
}
