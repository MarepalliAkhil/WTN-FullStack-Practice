package com.wipro.placement.company.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDate;

// One step of the selection process of a drive, for example "1. Online test", "2. Technical interview"
@Entity
@Table(name = "drive_rounds")
public class DriveRound {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer roundId;

    @ManyToOne(optional = false)
    @JoinColumn(name = "drive_id", nullable = false)
    private Drive drive;

    // 1, 2, 3 ... the order of the rounds
    @Column(nullable = false)
    private Integer roundNo;

    @Column(nullable = false, length = 80)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(length = 10)
    private RoundMode mode;

    private LocalDate roundDate;

    @Column(length = 120)
    private String venue;

    public DriveRound() {
    }

    public DriveRound(Integer roundNo, String name, RoundMode mode, LocalDate roundDate, String venue) {
        this.roundNo = roundNo;
        this.name = name;
        this.mode = mode;
        this.roundDate = roundDate;
        this.venue = venue;
    }

    public Integer getRoundId() {
        return roundId;
    }

    public Drive getDrive() {
        return drive;
    }

    public void setDrive(Drive drive) {
        this.drive = drive;
    }

    public Integer getRoundNo() {
        return roundNo;
    }

    public String getName() {
        return name;
    }

    public RoundMode getMode() {
        return mode;
    }

    public LocalDate getRoundDate() {
        return roundDate;
    }

    public String getVenue() {
        return venue;
    }
}
