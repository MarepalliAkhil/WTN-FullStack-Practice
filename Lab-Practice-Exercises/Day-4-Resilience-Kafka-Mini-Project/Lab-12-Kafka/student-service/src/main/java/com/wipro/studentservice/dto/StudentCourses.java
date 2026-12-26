package com.wipro.studentservice.dto;

import com.wipro.studentservice.client.CourseDto;

import java.util.List;

// Answer of GET /students/{id}/courses.
// fromFallback = true means Course Service could not be used and the fallback method answered.
public record StudentCourses(Integer studentId, String studentName, String department,
                             List<CourseDto> courses, boolean fromFallback, String message) {
}
