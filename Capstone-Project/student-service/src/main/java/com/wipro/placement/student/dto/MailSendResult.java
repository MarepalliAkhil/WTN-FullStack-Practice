package com.wipro.placement.student.dto;

public record MailSendResult(Integer campaignId, int recipients, int notified, boolean mailOn, String message) {
}
