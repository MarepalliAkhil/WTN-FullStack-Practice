package com.wipro.placement.application.controller;

import com.wipro.placement.application.dto.DriveStats;
import com.wipro.placement.application.dto.ReportSummary;
import com.wipro.placement.application.entity.PlacementRecord;
import com.wipro.placement.application.service.PlacementRecordService;
import com.wipro.placement.application.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Reports", description = "Placement records and statistics (ADMIN, FACULTY)")
@RestController
public class ReportController {

    private final ReportService reportService;
    private final PlacementRecordService recordService;

    public ReportController(ReportService reportService, PlacementRecordService recordService) {
        this.reportService = reportService;
        this.recordService = recordService;
    }

    @Operation(summary = "Statistics of one drive: applications, each round reached / cleared, offers (ADMIN, FACULTY)")
    @GetMapping("/reports/drives/{driveId}")
    public DriveStats driveStats(@PathVariable int driveId) {
        return reportService.driveStats(driveId);
    }

    @Operation(summary = "Placement statistics: totals, percentage, packages, by branch and by company")
    @GetMapping("/reports/summary")
    public ReportSummary summary() {
        return reportService.summary();
    }

    @Operation(summary = "Placement record of every registered student, optionally only placed / not placed")
    @GetMapping("/placement-records")
    public List<PlacementRecord> records(@RequestParam(required = false) Boolean placed) {
        return recordService.list(placed);
    }
}
