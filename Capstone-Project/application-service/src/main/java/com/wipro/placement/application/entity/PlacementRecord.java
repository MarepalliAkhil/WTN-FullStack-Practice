package com.wipro.placement.application.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

// One row per registered student (created from the Kafka event student-registered);
// marked placed when the student is SELECTED for a full-time job. Used for the reports.
@Entity
@Table(name = "placement_records")
public class PlacementRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer recordId;

    @Column(nullable = false, unique = true)
    private Integer studentId;

    @Column(length = 60)
    private String studentName;

    @Column(length = 15)
    private String rollNumber;

    @Column(length = 10)
    private String branch;

    private Integer graduationYear;

    private boolean placed;

    @Column(length = 80)
    private String companyName;

    private Double packageLpa;

    private LocalDateTime registeredAt;

    private LocalDateTime placedAt;

    public PlacementRecord() {
    }

    public PlacementRecord(Integer studentId, String studentName, String rollNumber, String branch,
                           Integer graduationYear, LocalDateTime registeredAt) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.rollNumber = rollNumber;
        this.branch = branch;
        this.graduationYear = graduationYear;
        this.registeredAt = registeredAt;
    }

    public Integer getRecordId() {
        return recordId;
    }

    public Integer getStudentId() {
        return studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getRollNumber() {
        return rollNumber;
    }

    public void setRollNumber(String rollNumber) {
        this.rollNumber = rollNumber;
    }

    public String getBranch() {
        return branch;
    }

    public void setBranch(String branch) {
        this.branch = branch;
    }

    public Integer getGraduationYear() {
        return graduationYear;
    }

    public void setGraduationYear(Integer graduationYear) {
        this.graduationYear = graduationYear;
    }

    public boolean isPlaced() {
        return placed;
    }

    public void setPlaced(boolean placed) {
        this.placed = placed;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public Double getPackageLpa() {
        return packageLpa;
    }

    public void setPackageLpa(Double packageLpa) {
        this.packageLpa = packageLpa;
    }

    public LocalDateTime getRegisteredAt() {
        return registeredAt;
    }

    public LocalDateTime getPlacedAt() {
        return placedAt;
    }

    public void setPlacedAt(LocalDateTime placedAt) {
        this.placedAt = placedAt;
    }
}
