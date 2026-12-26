package com.wipro.placement.company.service;

import com.wipro.placement.company.entity.Drive;
import com.wipro.placement.company.entity.DriveStatus;
import com.wipro.placement.company.entity.JobType;
import com.wipro.placement.company.entity.WorkMode;

import java.util.Locale;

// Search and filter options of GET /drives. Every option is optional (null = no filter).
public record DriveFilter(DriveStatus status, Integer companyId, JobType jobType, WorkMode workMode,
                          Double minPackage, String location, String q) {

    public static DriveFilter none() {
        return new DriveFilter(null, null, null, null, null, null, null);
    }

    public boolean matches(Drive d) {
        return (status == null || d.getStatus() == status)
                && (jobType == null || d.getJobType() == jobType)
                && (workMode == null || d.getWorkMode() == workMode)
                && (minPackage == null || d.getPackageLpa() >= minPackage)
                && contains(d.getJobLocation(), location)
                && (isBlank(q) || contains(d.getJobRole(), q) || contains(d.getCompany().getName(), q)
                    || contains(d.getRequiredSkills(), q));
    }

    private static boolean contains(String text, String part) {
        if (isBlank(part)) {
            return true;
        }
        return text != null && text.toLowerCase(Locale.ROOT).contains(part.trim().toLowerCase(Locale.ROOT));
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
