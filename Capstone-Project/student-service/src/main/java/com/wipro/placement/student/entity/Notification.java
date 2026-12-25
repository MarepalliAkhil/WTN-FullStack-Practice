package com.wipro.placement.student.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

// A message shown on the student's dashboard
@Entity
@Table(name = "notifications", indexes = @Index(name = "idx_notification_student", columnList = "studentId"))
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer notificationId;

    @Column(nullable = false)
    private Integer studentId;

    // varchar (not a MySQL enum) so new types never need a database change
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "varchar(25)")
    private NotificationType type;

    @Column(nullable = false, length = 500)
    private String message;

    private boolean readFlag;

    private LocalDateTime createdAt;

    public Notification() {
    }

    public Notification(Integer studentId, NotificationType type, String message) {
        this.studentId = studentId;
        this.type = type;
        this.message = message;
        this.createdAt = LocalDateTime.now();
    }

    public Integer getNotificationId() {
        return notificationId;
    }

    public Integer getStudentId() {
        return studentId;
    }

    public NotificationType getType() {
        return type;
    }

    public String getMessage() {
        return message;
    }

    public boolean isReadFlag() {
        return readFlag;
    }

    public void setReadFlag(boolean readFlag) {
        this.readFlag = readFlag;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
