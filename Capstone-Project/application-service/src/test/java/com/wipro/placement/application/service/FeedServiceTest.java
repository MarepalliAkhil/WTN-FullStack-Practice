package com.wipro.placement.application.service;

import com.wipro.placement.application.TestData;
import com.wipro.placement.application.client.DriveDto;
import com.wipro.placement.application.dto.FeedResponse;
import com.wipro.placement.application.entity.ApplicationStatus;
import com.wipro.placement.application.entity.JobApplication;
import com.wipro.placement.application.repository.ApplicationRepository;
import com.wipro.placement.application.repository.PlacementRecordRepository;
import com.wipro.placement.application.security.AuthUser;
import com.wipro.placement.application.security.Role;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class FeedServiceTest {

    private static final Clock CLOCK = Clock.fixed(Instant.parse("2027-01-01T06:00:00Z"), ZoneId.of("Asia/Kolkata"));

    private final DriveDetailsService drives = mock(DriveDetailsService.class);
    private final RemoteLookup remote = mock(RemoteLookup.class);
    private final ApplicationRepository applications = mock(ApplicationRepository.class);
    private final PlacementRecordRepository records = mock(PlacementRecordRepository.class);
    private final FeedService service = new FeedService(drives, remote, new EligibilityChecker(), applications,
            records, CLOCK);
    private final AuthUser student = new AuthUser("ravi@university.edu", Role.STUDENT, 5);

    @Test
    void feed_tagsEligibleAndApplied_eligibleFirst() {
        DriveDto eligible = TestData.drive();
        DriveDto d = TestData.drive();
        DriveDto mechOnly = new DriveDto(4, 2, "L&T", "Site Engineer", "FULL_TIME", null, null, null, 5.0, null,
                null, 6.0, 0, 2027, null, null, null, false, List.of("MECH"), List.of(), d.rounds(), List.of(),
                false, d.lastDateToApply().minusDays(5), null, "OPEN");
        when(drives.openDrives()).thenReturn(Optional.of(List.of(mechOnly, eligible)));
        when(remote.student(5)).thenReturn(TestData.verified());
        JobApplication applied = new JobApplication();
        applied.setApplicationId(40);
        applied.setDriveId(3);
        applied.setStatus(ApplicationStatus.APPLIED);
        when(applications.findByStudentIdOrderByAppliedAtDesc(5)).thenReturn(List.of(applied));

        FeedResponse f = service.feed(student);

        assertTrue(f.available());
        assertEquals(List.of(3, 4), f.items().stream().map(i -> i.drive().driveId()).toList());
        assertTrue(f.items().get(0).eligible());
        assertEquals("Applied", f.items().get(0).applicationStage());
        assertFalse(f.items().get(1).eligible());
    }

    @Test
    void companyServiceDown_feedSaysSo() {
        when(drives.openDrives()).thenReturn(Optional.empty());

        FeedResponse f = service.feed(student);

        assertFalse(f.available());
        assertEquals(FeedService.UNAVAILABLE, f.message());
    }
}
