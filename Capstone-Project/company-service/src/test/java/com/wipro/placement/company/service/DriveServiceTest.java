package com.wipro.placement.company.service;

import com.wipro.placement.company.dto.DriveRequest;
import com.wipro.placement.company.dto.DriveResponse;
import com.wipro.placement.company.dto.QuestionRequest;
import com.wipro.placement.company.dto.RoundRequest;
import com.wipro.placement.company.entity.Branch;
import com.wipro.placement.company.entity.Company;
import com.wipro.placement.company.entity.Drive;
import com.wipro.placement.company.entity.DriveStatus;
import com.wipro.placement.company.entity.JobType;
import com.wipro.placement.company.entity.QuestionType;
import com.wipro.placement.company.entity.RoundMode;
import com.wipro.placement.company.entity.WorkMode;
import com.wipro.placement.company.event.DrivePublishedEvent;
import com.wipro.placement.company.event.EventPublisher;
import com.wipro.placement.company.event.Topics;
import com.wipro.placement.company.repository.DriveRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DriveServiceTest {

    // "today" is fixed at 1 January 2027 for these tests
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2027-01-01T06:00:00Z"), ZoneId.of("Asia/Kolkata"));

    @Mock
    private DriveRepository repository;

    @Mock
    private CompanyService companyService;

    @Mock
    private EventPublisher publisher;

    private DriveService service;

    private final Company infosys = new Company("Infosys", "IT Services", null, "Bengaluru", null);

    @BeforeEach
    void setUp() {
        infosys.setCompanyId(1);
        service = new DriveService(repository, companyService, publisher, CLOCK);
    }

    private DriveRequest request(DriveStatus status, LocalDate lastDate) {
        return new DriveRequest(1, null, "Systems Engineer", JobType.FULL_TIME, "Bengaluru", WorkMode.ON_SITE, 50,
                null, "Build enterprise applications", 6.5, 5.5, null, 50000, 12,
                6.5, 0, 2027, 60.0, null, "Java, SQL", false, Set.of(Branch.CSE, Branch.IT),
                new java.util.LinkedHashSet<>(List.of("Health insurance", " Relocation support ")),
                List.of(new RoundRequest("Online test", RoundMode.ONLINE, null, null),
                        new RoundRequest("Technical interview", RoundMode.OFFLINE, null, "Block C"),
                        new RoundRequest("HR interview", RoundMode.OFFLINE, null, null)),
                List.of(new QuestionRequest("Are you open to relocation?", QuestionType.YES_NO, null, true),
                        new QuestionRequest("Preferred city", QuestionType.CHOICE,
                                List.of("Bengaluru", "Hyderabad", " "), false)),
                null, lastDate, null, status);
    }

    private Drive drive(DriveStatus status) {
        Drive d = new Drive();
        d.setDriveId(10);
        d.setCompany(infosys);
        d.setJobRole("Systems Engineer");
        d.setJobType(JobType.FULL_TIME);
        d.setPackageLpa(6.5);
        d.setMinCgpa(6.5);
        d.setMaxBacklogs(0);
        d.setGraduationYear(2027);
        d.setBranches(Set.of(Branch.CSE));
        d.setLastDateToApply(LocalDate.of(2027, 1, 15));
        d.setStatus(status);
        return d;
    }

    @Test
    void createOpenDrive_savesAndPublishesEventForEligibleStudents() {
        when(companyService.forDrive(null, 1)).thenReturn(infosys);
        when(repository.save(any(Drive.class))).thenAnswer(i -> {
            Drive d = i.getArgument(0);
            d.setDriveId(10);
            return d;
        });

        service.create(request(DriveStatus.OPEN, LocalDate.of(2027, 1, 15)));

        ArgumentCaptor<Object> event = ArgumentCaptor.forClass(Object.class);
        verify(publisher).publish(eq(Topics.DRIVE_PUBLISHED), eq(10), event.capture());
        DrivePublishedEvent e = (DrivePublishedEvent) event.getValue();
        assertEquals("Infosys", e.companyName());
        assertEquals(java.util.List.of("CSE", "IT"), e.branches());
    }

    @Test
    void createDraft_noEvent() {
        when(companyService.forDrive(null, 1)).thenReturn(infosys);
        when(repository.save(any(Drive.class))).thenAnswer(i -> i.getArgument(0));

        service.create(request(null, LocalDate.of(2027, 1, 15)));

        verify(publisher, never()).publish(anyString(), any(), any());
    }

    @Test
    void createOpenDrive_withPastLastDate_400() {
        when(companyService.forDrive(null, 1)).thenReturn(infosys);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.create(request(DriveStatus.OPEN, LocalDate.of(2026, 12, 31))));

        assertEquals(400, ex.getStatusCode().value());
        verify(repository, never()).save(any());
    }

    @Test
    void createClosedDrive_400() {
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.create(request(DriveStatus.CLOSED, LocalDate.of(2027, 1, 15))));
        assertEquals(400, ex.getStatusCode().value());
    }

    @Test
    void openDraftDrive_publishes() {
        when(repository.findById(10)).thenReturn(Optional.of(drive(DriveStatus.DRAFT)));
        when(repository.save(any(Drive.class))).thenAnswer(i -> i.getArgument(0));

        assertEquals(DriveStatus.OPEN, service.changeStatus(10, DriveStatus.OPEN).status());
        verify(publisher).publish(eq(Topics.DRIVE_PUBLISHED), eq(10), any());
    }

    @Test
    void notAllowedStatusChange_400() {
        when(repository.findById(10)).thenReturn(Optional.of(drive(DriveStatus.OPEN)));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.changeStatus(10, DriveStatus.DRAFT));

        assertEquals("Status cannot change from OPEN to DRAFT", ex.getReason());
    }

    @Test
    void deleteOpenDrive_409_deleteDraft_ok() {
        when(repository.findById(10)).thenReturn(Optional.of(drive(DriveStatus.OPEN)));
        assertEquals(409, assertThrows(ResponseStatusException.class, () -> service.delete(10)).getStatusCode().value());

        Drive draft = drive(DriveStatus.DRAFT);
        when(repository.findById(11)).thenReturn(Optional.of(draft));
        service.delete(11);
        verify(repository).delete(draft);
    }

    @Test
    void completedDrive_cannotBeUpdated() {
        when(repository.findById(10)).thenReturn(Optional.of(drive(DriveStatus.COMPLETED)));

        assertThrows(ResponseStatusException.class,
                () -> service.update(10, request(null, LocalDate.of(2027, 1, 15))));
    }

    @Test
    void create_savesRoundsInOrder_questions_benefits_andDefaultResumeRequired() {
        when(companyService.forDrive(null, 1)).thenReturn(infosys);
        when(repository.save(any(Drive.class))).thenAnswer(i -> i.getArgument(0));

        DriveResponse r = service.create(request(null, LocalDate.of(2027, 1, 15)));

        assertEquals(List.of(1, 2, 3), r.rounds().stream().map(DriveResponse.Round::roundNo).toList());
        assertEquals("Technical interview", r.rounds().get(1).name());
        assertEquals(List.of("Health insurance", "Relocation support"), r.benefits());
        assertEquals(QuestionType.CHOICE, r.questions().get(1).type());
        // the blank option is dropped
        assertEquals(List.of("Bengaluru", "Hyderabad"), r.questions().get(1).options());
        assertTrue(r.resumeRequired());
        assertEquals(12, r.bondMonths());
        assertEquals(60.0, r.minTenthPercent());
    }

    @Test
    void search_filtersByJobTypeMinPackageAndText() {
        Drive infosysDrive = drive(DriveStatus.OPEN);
        infosysDrive.setRequiredSkills("Java, SQL");
        Drive internship = drive(DriveStatus.OPEN);
        internship.setDriveId(11);
        internship.setJobRole("Data Intern");
        internship.setJobType(JobType.INTERNSHIP);
        internship.setPackageLpa(3.0);
        when(repository.findAllByOrderByLastDateToApplyDesc()).thenReturn(List.of(infosysDrive, internship));

        assertEquals(List.of(11), ids(new DriveFilter(null, null, JobType.INTERNSHIP, null, null, null, null)));
        assertEquals(List.of(10), ids(new DriveFilter(null, null, null, null, 5.0, null, null)));
        assertEquals(List.of(10), ids(new DriveFilter(null, null, null, null, null, null, "sql")));
        assertEquals(List.of(10, 11), ids(new DriveFilter(null, null, null, null, null, null, "infosys")));
        assertEquals(List.of(), ids(new DriveFilter(null, null, null, null, null, "Pune", null)));
    }

    private List<Integer> ids(DriveFilter f) {
        return service.search(f).stream().map(DriveResponse::driveId).toList();
    }

    @Test
    void closeExpiredDrives_closesOpenDrivesPastTheLastDate() {
        Drive expired = drive(DriveStatus.OPEN);
        expired.setLastDateToApply(LocalDate.of(2026, 12, 31));
        when(repository.findByStatusAndLastDateToApplyBefore(DriveStatus.OPEN, LocalDate.of(2027, 1, 1)))
                .thenReturn(List.of(expired));

        assertEquals(1, service.closeExpiredDrives());
        assertEquals(DriveStatus.CLOSED, expired.getStatus());
    }

    @Test
    void eligible_appliesTenthAndTwelfthMinimums() {
        Drive needs60 = drive(DriveStatus.OPEN);
        needs60.setMinTenthPercent(60.0);
        when(repository.findEligible(Branch.CSE, 8.0, 0, 2027, LocalDate.of(2027, 1, 1))).thenReturn(List.of(needs60));

        assertEquals(1, service.eligible(Branch.CSE, 8.0, 0, 2027, 75.0, 70.0).size());
        assertEquals(0, service.eligible(Branch.CSE, 8.0, 0, 2027, 55.0, 70.0).size());
        assertEquals(0, service.eligible(Branch.CSE, 8.0, 0, 2027, null, null).size());
    }
}
