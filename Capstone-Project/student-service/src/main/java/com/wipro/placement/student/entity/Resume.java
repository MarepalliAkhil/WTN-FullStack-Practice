package com.wipro.placement.student.entity;

import jakarta.persistence.Basic;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

// A resume (PDF) uploaded by a student. A student can keep up to 5 and picks one for each application.
@Entity
@Table(name = "resumes", indexes = @Index(name = "idx_resume_student", columnList = "studentId"))
public class Resume {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer resumeId;

    @Column(nullable = false)
    private Integer studentId;

    // the name the student gives it, for example "Java developer resume"
    @Column(nullable = false, length = 60)
    private String title;

    @Column(nullable = false, length = 150)
    private String fileName;

    @Column(nullable = false)
    private Integer sizeBytes;

    // the PDF itself (at most 2 MB)
    @Basic(fetch = FetchType.LAZY)
    @Column(nullable = false, columnDefinition = "MEDIUMBLOB")
    private byte[] data;

    @Column(nullable = false)
    private boolean defaultResume;

    private LocalDateTime uploadedAt;

    public Resume() {
    }

    public Resume(Integer studentId, String title, String fileName, byte[] data) {
        this.studentId = studentId;
        this.title = title;
        this.fileName = fileName;
        this.data = data;
        this.sizeBytes = data.length;
        this.uploadedAt = LocalDateTime.now();
    }

    public Integer getResumeId() {
        return resumeId;
    }

    public void setResumeId(Integer resumeId) {
        this.resumeId = resumeId;
    }

    public Integer getStudentId() {
        return studentId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getFileName() {
        return fileName;
    }

    public Integer getSizeBytes() {
        return sizeBytes;
    }

    public byte[] getData() {
        return data;
    }

    public boolean isDefaultResume() {
        return defaultResume;
    }

    public void setDefaultResume(boolean defaultResume) {
        this.defaultResume = defaultResume;
    }

    public LocalDateTime getUploadedAt() {
        return uploadedAt;
    }
}
