package com.wipro.placement.student.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

// An e-mail written by the ADMIN and sent to a group of candidates or recruiters
@Entity
@Table(name = "mail_campaigns")
public class MailCampaign {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer campaignId;

    @Column(nullable = false, length = 150)
    private String subject;

    @Column(nullable = false, length = 5000)
    private String message;

    // who it went to, in words, e.g. "Verified students (CSE, IT)"
    @Column(nullable = false, length = 300)
    private String audience;

    private int recipients;

    private boolean alsoNotified;

    @Column(nullable = false, length = 100)
    private String sentBy;

    private LocalDateTime createdAt;

    public MailCampaign() {
    }

    public MailCampaign(String subject, String message, String audience, int recipients, boolean alsoNotified,
                        String sentBy) {
        this.subject = subject;
        this.message = message;
        this.audience = audience.length() > 300 ? audience.substring(0, 297) + "..." : audience;
        this.recipients = recipients;
        this.alsoNotified = alsoNotified;
        this.sentBy = sentBy;
        this.createdAt = LocalDateTime.now();
    }

    public Integer getCampaignId() {
        return campaignId;
    }

    public String getSubject() {
        return subject;
    }

    public String getMessage() {
        return message;
    }

    public String getAudience() {
        return audience;
    }

    public int getRecipients() {
        return recipients;
    }

    public boolean isAlsoNotified() {
        return alsoNotified;
    }

    public String getSentBy() {
        return sentBy;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
