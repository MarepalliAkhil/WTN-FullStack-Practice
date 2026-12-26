package com.wipro.studentservice.service;

import com.wipro.studentservice.client.CourseClient;
import com.wipro.studentservice.client.CourseDto;
import com.wipro.studentservice.dto.StudentCourses;
import com.wipro.studentservice.entity.Student;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

// Exercises 1 and 2 (Day 11): the call to Course Service is protected by a circuit breaker.
// The method must be in a separate Spring bean so the @CircuitBreaker proxy is used.
@Service
public class CourseLookupService {

    private static final Logger log = LoggerFactory.getLogger(CourseLookupService.class);

    private final CourseClient courseClient;

    public CourseLookupService(CourseClient courseClient) {
        this.courseClient = courseClient;
    }

    @CircuitBreaker(name = "courseService", fallbackMethod = "coursesFallback")
    public StudentCourses coursesFor(Student student) {
        List<CourseDto> courses = courseClient.getCoursesByDepartment(student.getDepartment());
        return new StudentCourses(student.getStudentId(), student.getStudentName(), student.getDepartment(),
                courses, false, "Courses loaded from Course Service");
    }

    // Fallback method: same parameters + the exception. Runs when the call fails OR the circuit is OPEN.
    public StudentCourses coursesFallback(Student student, Throwable error) {
        log.warn("Fallback for student {}: {}", student.getStudentId(), error.toString());
        return new StudentCourses(student.getStudentId(), student.getStudentName(), student.getDepartment(),
                List.of(), true, "Course Service is unavailable right now. Please try again later.");
    }
}
