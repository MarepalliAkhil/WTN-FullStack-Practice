package com.wipro.placement.application.event;

// Kafka topic names used in the system
public final class Topics {

    public static final String STUDENT_REGISTERED = "student-registered";
    public static final String STUDENT_UPDATED = "student-updated";
    public static final String STUDENT_DELETED = "student-deleted";
    public static final String DRIVE_PUBLISHED = "drive-published";
    public static final String APPLICATION_STATUS_CHANGED = "application-status-changed";

    private Topics() {
    }
}
