package com.wipro.marksservice.dto;

import java.util.List;

// Built from 3 services: Marks (own DB) + Student Service + Course Service (both through Feign)
public record ReportCard(Integer studentId, String studentName, String department,
                         List<Line> courses, double average, String result) {

    public record Line(Integer courseId, String courseName, Integer credits, Double score) {
    }
}
