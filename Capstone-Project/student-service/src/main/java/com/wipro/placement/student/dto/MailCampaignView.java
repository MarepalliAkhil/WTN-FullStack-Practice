package com.wipro.placement.student.dto;

import java.time.LocalDateTime;

public record MailCampaignView(Integer campaignId, String subject, String message, String audience, int recipients,
                               boolean alsoNotified, String sentBy, LocalDateTime createdAt, long sent, long failed,
                               long notSent, long skipped) {
}
