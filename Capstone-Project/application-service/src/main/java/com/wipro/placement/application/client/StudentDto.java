package com.wipro.placement.application.client;

// A student profile as returned by Student Service
public record StudentDto(Integer studentId, String rollNumber, String fullName, String email, String phone,
                         String branch, Integer graduationYear, Double cgpa, Integer backlogs, Double tenthPercent,
                         Double twelfthPercent, String skills, String verificationStatus) {
}
