package com.wipro.placement.student.dto;

import com.wipro.placement.student.entity.MailLog;
import com.wipro.placement.student.entity.MailStatus;

import java.time.LocalDateTime;

public record MailLogView(Integer mailId, String to, String subject, Integer campaignId, MailStatus status,
                          String error, LocalDateTime createdAt) {

    public static MailLogView of(MailLog m) {
        return new MailLogView(m.getMailId(), m.getToAddress(), m.getSubject(), m.getCampaignId(), m.getStatus(),
                m.getError(), m.getCreatedAt());
    }
}
