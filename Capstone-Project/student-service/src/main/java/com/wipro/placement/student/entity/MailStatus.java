package com.wipro.placement.student.entity;

// What happened to one e-mail
public enum MailStatus {
    SENT,           // accepted by the mail server (Gmail)
    FAILED,         // the mail server refused it or could not be reached
    NOT_SENT,       // e-mail is switched off: no MAIL_PASSWORD (Google app password) yet
    SKIPPED         // a test address (example.com, .test ...) that can never receive mail
}
