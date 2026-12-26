package com.wipro.placement.company.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

// Every minute: OPEN drives whose last date to apply has passed become CLOSED automatically
@Component
public class DriveAutoCloser {

    private static final Logger log = LoggerFactory.getLogger(DriveAutoCloser.class);

    private final DriveService driveService;

    public DriveAutoCloser(DriveService driveService) {
        this.driveService = driveService;
    }

    @Scheduled(fixedDelayString = "${app.drives.auto-close-ms:60000}", initialDelay = 10000)
    public void closeExpiredDrives() {
        try {
            int closed = driveService.closeExpiredDrives();
            if (closed > 0) {
                log.info("Closed {} drive(s) whose last date to apply has passed", closed);
            }
        } catch (RuntimeException e) {
            log.warn("Automatic closing of expired drives failed: {}", e.getMessage());
        }
    }
}
