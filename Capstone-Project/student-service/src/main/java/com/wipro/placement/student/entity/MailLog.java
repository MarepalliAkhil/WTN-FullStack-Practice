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

// One e-mail sent (or not) by the system: automatic mails and the admin's own mails.
// The ADMIN sees this list on the E-mails page. The text of the mail is not stored.
@Entity
@Table(name = "mail_log", indexes = {
        @Index(name = "idx_mail_log_campaign", columnList = "campaignId"),
        @Index(name = "idx_mail_log_to", columnList = "toAddress")})
public class MailLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer mailId;

    @Column(nullable = false, length = 150)
    private String toAddress;

    @Column(nullable = false, length = 200)
    private String subject;

    // null for an automatic mail, else the admin's mail it belongs to
    private Integer campaignId;

    // varchar (not a MySQL enum) so new values never need a database change
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "varchar(20)")
    private MailStatus status;

    @Column(length = 300)
    private String error;

    private LocalDateTime createdAt;

    public MailLog() {
    }

    public MailLog(String toAddress, String subject, Integer campaignId, MailStatus status, String error) {
        this.toAddress = cut(toAddress, 150);
        this.subject = cut(subject, 200);
        this.campaignId = campaignId;
        this.status = status;
        this.error = cut(error, 300);
        this.createdAt = LocalDateTime.now();
    }

    private static String cut(String s, int max) {
        return s == null || s.length() <= max ? s : s.substring(0, max - 3) + "...";
    }

    public Integer getMailId() {
        return mailId;
    }

    public String getToAddress() {
        return toAddress;
    }

    public String getSubject() {
        return subject;
    }

    public Integer getCampaignId() {
        return campaignId;
    }

    public MailStatus getStatus() {
        return status;
    }

    public String getError() {
        return error;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
