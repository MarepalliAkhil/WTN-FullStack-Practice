package com.wipro.placement.application.dto;

import java.util.List;
import java.util.Map;

public record ReportSummary(long totalStudents, long placedStudents, double placementPercentage,
                            Double highestPackageLpa, Double averagePackageLpa, long totalApplications,
                            Map<String, Long> applicationsByStatus, List<BranchStats> byBranch,
                            List<CompanyStats> byCompany) {

    public record BranchStats(String branch, long registered, long placed, double placementPercentage) {
    }

    public record CompanyStats(String companyName, long offers, Double highestPackageLpa) {
    }
}
