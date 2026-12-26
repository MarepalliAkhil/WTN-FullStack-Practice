package com.wipro.placement.application.client;

// One of the student's resumes (without the file) as returned by Student Service
public record ResumeDto(Integer resumeId, Integer studentId, String title, String fileName) {
}
