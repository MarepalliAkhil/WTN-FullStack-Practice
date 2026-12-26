package com.wipro.placement.application.service;

import com.wipro.placement.application.dto.ReportSummary;
import com.wipro.placement.application.entity.ApplicationStatus;
import com.wipro.placement.application.entity.JobApplication;
import com.wipro.placement.application.entity.PlacementRecord;
import com.wipro.placement.application.repository.ApplicationRepository;
import com.wipro.placement.application.repository.PlacementRecordRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReportServiceTest {

    @Mock
    private PlacementRecordRepository recordRepository;

    @Mock
    private ApplicationRepository applicationRepository;

    @Mock
    private RemoteLookup remote;

    @InjectMocks
    private ReportService service;

    private PlacementRecord record(int id, String branch, Double pkg) {
        PlacementRecord r = new PlacementRecord(id, "S" + id, "R" + id, branch, 2027, null);
        if (pkg != null) {
            r.setPlaced(true);
            r.setPackageLpa(pkg);
        }
        return r;
    }

    private JobApplication app(String company, ApplicationStatus status, double pkg) {
        JobApplication a = new JobApplication();
        a.setCompanyName(company);
        a.setStatus(status);
        a.setPackageLpa(pkg);
        return a;
    }

    @Test
    void summary_totalsPercentagesPackagesBranchesAndCompanies() {
        when(recordRepository.findAll()).thenReturn(List.of(record(1, "CSE", 6.5), record(2, "CSE", 12.0),
                record(3, "ECE", null), record(4, "IT", null)));
        when(applicationRepository.findAll()).thenReturn(List.of(app("Infosys", ApplicationStatus.SELECTED, 6.5),
                app("Amazon", ApplicationStatus.SELECTED, 12.0), app("Infosys", ApplicationStatus.REJECTED, 6.5),
                app("TCS", ApplicationStatus.APPLIED, 4.0)));

        ReportSummary r = service.summary();

        assertEquals(4, r.totalStudents());
        assertEquals(2, r.placedStudents());
        assertEquals(50.0, r.placementPercentage());
        assertEquals(12.0, r.highestPackageLpa());
        assertEquals(9.25, r.averagePackageLpa());
        assertEquals(2L, r.applicationsByStatus().get("SELECTED"));
        assertEquals(new ReportSummary.BranchStats("CSE", 2, 2, 100.0), r.byBranch().get(0));
        assertEquals(new ReportSummary.BranchStats("ECE", 1, 0, 0.0), r.byBranch().get(1));
        assertEquals(2, r.byCompany().size());
        assertEquals("Amazon", r.byCompany().get(0).companyName());
    }

    @Test
    void emptySystem_noDivisionByZero() {
        when(recordRepository.findAll()).thenReturn(List.of());
        when(applicationRepository.findAll()).thenReturn(List.of());

        ReportSummary r = service.summary();

        assertEquals(0.0, r.placementPercentage());
        assertNull(r.highestPackageLpa());
        assertNull(r.averagePackageLpa());
    }

    @Test
    void driveStats_reachedCurrentAndClearedPerRound_andOffers() {
        when(remote.drive(3)).thenReturn(com.wipro.placement.application.TestData.drive());
        JobApplication applied = stage(ApplicationStatus.APPLIED, 0, null);
        JobApplication inRound2 = stage(ApplicationStatus.IN_PROCESS, 2, null);
        JobApplication rejectedRound1 = stage(ApplicationStatus.REJECTED, 1, null);
        JobApplication accepted = stage(ApplicationStatus.SELECTED, 3, com.wipro.placement.application.entity.OfferStatus.ACCEPTED);
        when(applicationRepository.findByDriveIdOrderByAppliedAtAsc(3))
                .thenReturn(java.util.List.of(applied, inRound2, rejectedRound1, accepted));

        com.wipro.placement.application.dto.DriveStats s = service.driveStats(3);

        assertEquals(4, s.totalApplications());
        assertEquals(1, s.underReview());
        assertEquals(1, s.offersAccepted());
        assertEquals(1, s.rejected());
        // round 1: reached by 3 (in round 2, rejected in round 1, selected); cleared by 2
        assertEquals(3, s.rounds().get(0).reached());
        assertEquals(2, s.rounds().get(0).cleared());
        assertEquals(1, s.rounds().get(1).current());
        assertEquals(1, s.rounds().get(2).reached());
    }

    private JobApplication stage(ApplicationStatus status, int round, com.wipro.placement.application.entity.OfferStatus offer) {
        JobApplication a = app("Infosys", status, 6.5);
        a.setCurrentRound(round);
        a.setOfferStatus(offer);
        return a;
    }
}
