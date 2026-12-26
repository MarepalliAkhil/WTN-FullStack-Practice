package com.wipro.studentservice.client;

// The course data that Course Service returns (only the fields we need)
public record CourseDto(Integer courseId, String courseName, Integer credits, String department) {
}
