package com.wipro.placement.company.event;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

// Sent to "drive-published" when a drive becomes OPEN; Student Service notifies and emails the eligible students
public record DrivePublishedEvent(Integer driveId, String companyName, String jobRole, String jobType,
                                  Double packageLpa, String jobLocation, List<String> branches, Double minCgpa,
                                  Integer maxBacklogs, Integer graduationYear, Double minTenthPercent,
                                  Double minTwelfthPercent, LocalDate lastDateToApply, LocalDateTime publishedAt) {
}
