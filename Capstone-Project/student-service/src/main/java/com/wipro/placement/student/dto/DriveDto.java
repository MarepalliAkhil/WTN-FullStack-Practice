package com.wipro.placement.student.dto;

import java.time.LocalDate;
import java.util.List;

// A placement drive as returned by Company Service
public record DriveDto(Integer driveId, Integer companyId, String companyName, String jobRole, String jobType,
                       Double packageLpa, String jobLocation, Double minCgpa, Integer maxBacklogs,
                       Integer graduationYear, List<String> branches, LocalDate lastDateToApply,
                       LocalDate driveDate, String status, String description) {
}
