package com.wipro.placement.student.event;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

// Received from Company Service (topic drive-published)
public record DrivePublishedEvent(Integer driveId, String companyName, String jobRole, String jobType,
                                  Double packageLpa, String jobLocation, List<String> branches, Double minCgpa,
                                  Integer maxBacklogs, Integer graduationYear, Double minTenthPercent,
                                  Double minTwelfthPercent, LocalDate lastDateToApply, LocalDateTime publishedAt) {
}
