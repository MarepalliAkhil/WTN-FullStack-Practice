package com.wipro.placement.student.dto;

import java.time.LocalDateTime;

// A resume without the file itself (the list in the portal and the drop-down when applying)
public record ResumeView(Integer resumeId, Integer studentId, String title, String fileName, Integer sizeBytes,
                         boolean defaultResume, LocalDateTime uploadedAt) {
}
