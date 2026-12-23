package com.wipro.student.dto;

// One row of the department report built by a JPQL query
public record DepartmentReport(String department, long totalStudents, double averageMarks) {
}
