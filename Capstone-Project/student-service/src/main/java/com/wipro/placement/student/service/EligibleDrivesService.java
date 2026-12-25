package com.wipro.placement.student.service;

import com.wipro.placement.student.client.CompanyClient;
import com.wipro.placement.student.dto.DriveDto;
import com.wipro.placement.student.dto.EligibleDrivesResponse;
import com.wipro.placement.student.entity.Student;
import com.wipro.placement.student.entity.VerificationStatus;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

// Calls Company Service through OpenFeign, protected by a Resilience4J circuit breaker.
// If Company Service is down (or the breaker is OPEN), the fallback answers at once with an empty
// list and a clear message, so the student dashboard keeps working.
@Service
public class EligibleDrivesService {

    static final String NOT_VERIFIED = "Your profile must be VERIFIED by the placement coordinator before you can apply.";
    static final String UNAVAILABLE = "The list of drives is temporarily unavailable. Please try again in a few minutes.";

    private static final Logger log = LoggerFactory.getLogger(EligibleDrivesService.class);

    private final CompanyClient companyClient;

    public EligibleDrivesService(CompanyClient companyClient) {
        this.companyClient = companyClient;
    }

    @CircuitBreaker(name = "companyService", fallbackMethod = "fallback")
    public EligibleDrivesResponse eligibleDrives(Student s) {
        List<DriveDto> drives = companyClient.eligibleDrives(s.getBranch().name(), s.getCgpa(), s.getBacklogs(),
                s.getGraduationYear(), s.getTenthPercent(), s.getTwelfthPercent());
        boolean verified = s.getVerificationStatus() == VerificationStatus.VERIFIED;
        return new EligibleDrivesResponse(true, verified, verified ? null : NOT_VERIFIED, drives);
    }

    public EligibleDrivesResponse fallback(Student s, Throwable error) {
        log.warn("Company Service call failed, fallback used: {}", error.toString());
        return new EligibleDrivesResponse(false, s.getVerificationStatus() == VerificationStatus.VERIFIED,
                UNAVAILABLE, List.of());
    }
}
