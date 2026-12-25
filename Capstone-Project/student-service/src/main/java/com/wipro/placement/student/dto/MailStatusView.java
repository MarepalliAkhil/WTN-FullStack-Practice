package com.wipro.placement.student.dto;

// Whether e-mail is working: shown at the top of the E-mails page
public record MailStatusView(boolean on, String from, String server, String offReason, long sent, long failed,
                             long notSent) {
}
