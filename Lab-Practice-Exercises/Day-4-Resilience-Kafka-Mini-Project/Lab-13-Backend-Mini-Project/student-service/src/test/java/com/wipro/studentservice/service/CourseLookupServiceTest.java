package com.wipro.studentservice.service;

import com.wipro.studentservice.client.CourseClient;
import com.wipro.studentservice.client.CourseDto;
import com.wipro.studentservice.dto.StudentCourses;
import com.wipro.studentservice.entity.Student;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

// Tests the normal path and the fallback method directly (the circuit breaker itself was tested live on Day 11)
@ExtendWith(MockitoExtension.class)
class CourseLookupServiceTest {

    @Mock
    private CourseClient courseClient;

    @InjectMocks
    private CourseLookupService courseLookupService;

    private final Student ravi = new Student("Ravi Kumar", "ravi@example.com", "CSE");

    @Test
    void coursesFor_returnsCoursesFromCourseService() {
        ravi.setStudentId(1);
        when(courseClient.getCoursesByDepartment("CSE"))
                .thenReturn(List.of(new CourseDto(1, "Java", 4, "CSE"), new CourseDto(2, "DBMS", 3, "CSE")));

        StudentCourses result = courseLookupService.coursesFor(ravi);

        assertFalse(result.fromFallback());
        assertEquals(2, result.courses().size());
    }

    @Test
    void fallback_returnsEmptyListAndMessage() {
        ravi.setStudentId(1);

        StudentCourses result = courseLookupService.coursesFallback(ravi, new RuntimeException("Connection refused"));

        assertTrue(result.fromFallback());
        assertTrue(result.courses().isEmpty());
        assertEquals("Course Service is unavailable right now. Please try again later.", result.message());
    }
}
