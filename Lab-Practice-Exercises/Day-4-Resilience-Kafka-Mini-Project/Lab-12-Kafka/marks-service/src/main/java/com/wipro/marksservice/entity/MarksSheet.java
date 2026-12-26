package com.wipro.marksservice.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

// Created by the Kafka consumer when a "student registered" event arrives:
// Marks Service now knows the student and is ready to record marks.
@Entity
@Table(name = "marks_sheets")
public class MarksSheet {

    @Id
    private Integer studentId;   // same id as in Student Service

    private String studentName;
    private String department;
    private LocalDateTime registeredAt;
    private LocalDateTime receivedAt;

    public MarksSheet() {
    }

    public MarksSheet(Integer studentId, String studentName, String department,
                      LocalDateTime registeredAt, LocalDateTime receivedAt) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.department = department;
        this.registeredAt = registeredAt;
        this.receivedAt = receivedAt;
    }

    public Integer getStudentId() {
        return studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getDepartment() {
        return department;
    }

    public LocalDateTime getRegisteredAt() {
        return registeredAt;
    }

    public LocalDateTime getReceivedAt() {
        return receivedAt;
    }
}
