package com.wipro.placement.application.dto;

import com.wipro.placement.application.client.DriveDto;

// drive = null and available = true: the drive no longer exists; available = false: Company Service is down
public record DriveLookup(DriveDto drive, boolean available) {
}
