package com.wipro.placement.application.dto;

import com.wipro.placement.application.client.DriveDto;
import com.wipro.placement.application.entity.ApplicationHistory;

import java.time.LocalDate;
import java.util.List;

// One of my applications for the timeline: the application, its history and the drive's rounds.
// driveDetailsAvailable = false when Company Service was down (circuit breaker fallback): the
// application is still shown, only the live drive details (rounds, status) are missing.
public record MyApplicationView(ApplicationView application, List<ApplicationHistory> history,
                                List<DriveDto.Round> rounds, String driveStatus, LocalDate lastDateToApply,
                                String jobLocation, boolean driveDetailsAvailable) {

    public static MyApplicationView of(ApplicationView a, List<ApplicationHistory> history, DriveLookup d) {
        DriveDto drive = d.drive();
        return new MyApplicationView(a, history, drive == null ? List.of() : drive.roundList(),
                drive == null ? null : drive.status(), drive == null ? null : drive.lastDateToApply(),
                drive == null ? null : drive.jobLocation(), d.available());
    }
}
