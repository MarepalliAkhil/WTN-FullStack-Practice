package com.wipro.placement.student.service;

import com.wipro.placement.student.TestProfiles;
import com.wipro.placement.student.client.CompanyClient;
import com.wipro.placement.student.dto.DriveDto;
import com.wipro.placement.student.dto.EligibleDrivesResponse;
import com.wipro.placement.student.entity.Branch;
import com.wipro.placement.student.entity.Student;
import com.wipro.placement.student.entity.VerificationStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

// The normal path and the circuit-breaker fallback (the breaker itself is tested live, see the README)
@ExtendWith(MockitoExtension.class)
class EligibleDrivesServiceTest {

    @Mock
    private CompanyClient companyClient;

    @InjectMocks
    private EligibleDrivesService service;

    private Student student(VerificationStatus status) {
        Student s = TestProfiles.student(5, "ravi@university.edu");
        s.setVerificationStatus(status);
        return s;
    }

    @Test
    void verifiedStudent_getsDrives() {
        DriveDto drive = new DriveDto(3, 1, "Infosys", "Systems Engineer", "FULL_TIME", 6.5, null, 6.5, 0, 2027,
                List.of("CSE"), LocalDate.of(2027, 1, 10), null, "OPEN", null);
        when(companyClient.eligibleDrives("CSE", 8.4, 0, 2027, 88.0, 91.0)).thenReturn(List.of(drive));

        EligibleDrivesResponse r = service.eligibleDrives(student(VerificationStatus.VERIFIED));

        assertTrue(r.serviceAvailable());
        assertTrue(r.profileVerified());
        assertEquals(1, r.drives().size());
    }

    @Test
    void pendingStudent_seesDrivesWithMessage() {
        when(companyClient.eligibleDrives("CSE", 8.4, 0, 2027, 88.0, 91.0)).thenReturn(List.of());

        EligibleDrivesResponse r = service.eligibleDrives(student(VerificationStatus.PENDING));

        assertFalse(r.profileVerified());
        assertEquals(EligibleDrivesService.NOT_VERIFIED, r.message());
    }

    @Test
    void fallback_whenCompanyServiceIsDown() {
        EligibleDrivesResponse r = service.fallback(student(VerificationStatus.VERIFIED), new IOException("Connection refused"));

        assertFalse(r.serviceAvailable());
        assertTrue(r.drives().isEmpty());
        assertEquals(EligibleDrivesService.UNAVAILABLE, r.message());
    }
}
