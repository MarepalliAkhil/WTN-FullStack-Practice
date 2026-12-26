package com.wipro.placement.application.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

// One step in the life of an application: who moved it, when, from which stage to which
@Entity
@Table(name = "application_history", indexes = @Index(name = "idx_history_application", columnList = "applicationId"))
public class ApplicationHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer historyId;

    @Column(nullable = false)
    private Integer applicationId;

    @Column(length = 100)
    private String fromStage;

    @Column(nullable = false, length = 100)
    private String toStage;

    @Column(length = 300)
    private String remarks;

    // e-mail of the user who made the change
    @Column(nullable = false, length = 100)
    private String changedBy;

    @Column(nullable = false)
    private LocalDateTime changedAt;

    public ApplicationHistory() {
    }

    public ApplicationHistory(Integer applicationId, String fromStage, String toStage, String remarks,
                              String changedBy, LocalDateTime changedAt) {
        this.applicationId = applicationId;
        this.fromStage = fromStage;
        this.toStage = toStage;
        this.remarks = remarks;
        this.changedBy = changedBy;
        this.changedAt = changedAt;
    }

    public Integer getHistoryId() {
        return historyId;
    }

    public Integer getApplicationId() {
        return applicationId;
    }

    public String getFromStage() {
        return fromStage;
    }

    public String getToStage() {
        return toStage;
    }

    public String getRemarks() {
        return remarks;
    }

    public String getChangedBy() {
        return changedBy;
    }

    public LocalDateTime getChangedAt() {
        return changedAt;
    }
}
