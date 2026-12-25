package com.wipro.monolith.marks;

import java.util.List;

// Built from THREE modules: student (name), department (name), course + marks (lines)
public record ReportCard(int studentId, String studentName, String department,
                         List<Line> courses, double average, String result) {

    public record Line(String courseName, int credits, double score) {
    }
}
