package com.wipro.placement.student.dto;

import com.wipro.placement.student.entity.MailStatus;

// The result of the admin's "Send a test e-mail" button: whether Gmail accepted it, and why not
public record MailTestResult(String to, MailStatus status, String message) {
}
