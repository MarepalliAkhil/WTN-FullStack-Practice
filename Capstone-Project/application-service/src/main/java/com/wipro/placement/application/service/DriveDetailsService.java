package com.wipro.placement.application.service;

import com.wipro.placement.application.client.CompanyClient;
import com.wipro.placement.application.client.DriveDto;
import com.wipro.placement.application.dto.DriveLookup;
import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

// Live drive details for "my applications", protected by a Resilience4J circuit breaker:
// if Company Service is down, the list is still shown (from the copied data) without the live details.
@Service
public class DriveDetailsService {

    private static final Logger log = LoggerFactory.getLogger(DriveDetailsService.class);

    private final CompanyClient companyClient;

    public DriveDetailsService(CompanyClient companyClient) {
        this.companyClient = companyClient;
    }

    @CircuitBreaker(name = "driveDetails", fallbackMethod = "unavailable")
    public DriveLookup details(int driveId) {
        try {
            return new DriveLookup(companyClient.getDrive(driveId), true);
        } catch (FeignException.NotFound e) {
            return new DriveLookup(null, true); // Company Service answered: the drive no longer exists
        }
    }

    // all OPEN drives for the job feed; empty Optional = Company Service is down (fallback)
    @CircuitBreaker(name = "driveDetails", fallbackMethod = "openDrivesUnavailable")
    public Optional<List<DriveDto>> openDrives() {
        return Optional.of(companyClient.drivesByStatus("OPEN"));
    }

    public Optional<List<DriveDto>> openDrivesUnavailable(Throwable error) {
        log.warn("Open drives fallback: {}", error.toString());
        return Optional.empty();
    }

    public DriveLookup unavailable(int driveId, Throwable error) {
        log.warn("Drive {} details fallback: {}", driveId, error.toString());
        return new DriveLookup(null, false);
    }
}
