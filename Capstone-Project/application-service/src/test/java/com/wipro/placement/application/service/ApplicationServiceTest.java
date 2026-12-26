package com.wipro.placement.application.service;

import com.wipro.placement.application.TestData;
import com.wipro.placement.application.client.ResumeDto;
import com.wipro.placement.application.dto.ApplicationView;
import com.wipro.placement.application.dto.ApplyRequest;
import com.wipro.placement.application.dto.BulkActionRequest;
import com.wipro.placement.application.dto.BulkActionResult;
import com.wipro.placement.application.entity.ApplicationHistory;
import com.wipro.placement.application.entity.ApplicationStatus;
import com.wipro.placement.application.entity.JobApplication;
import com.wipro.placement.application.entity.OfferStatus;
import com.wipro.placement.application.entity.PlacementRecord;
import com.wipro.placement.application.event.ApplicationStatusChangedEvent;
import com.wipro.placement.application.event.EventPublisher;
import com.wipro.placement.application.event.Topics;
import com.wipro.placement.application.repository.ApplicationHistoryRepository;
import com.wipro.placement.application.repository.ApplicationRepository;
import com.wipro.placement.application.repository.PlacementRecordRepository;
import com.wipro.placement.application.security.AuthUser;
import com.wipro.placement.application.security.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ApplicationServiceTest {

    private static final Clock CLOCK = Clock.fixed(Instant.parse("2027-01-01T06:00:00Z"), ZoneId.of("Asia/Kolkata"));

    @Mock
    private ApplicationRepository repository;

    @Mock
    private ApplicationHistoryRepository historyRepository;

    @Mock
    private PlacementRecordRepository recordRepository;

    @Mock
    private RemoteLookup remote;

    @Mock
    private DriveDetailsService driveDetailsService;

    @Mock
    private EventPublisher publisher;

    private ApplicationService service;

    private final AuthUser student = new AuthUser("ravi@university.edu", Role.STUDENT, 5);
    private final AuthUser faculty = new AuthUser("faculty@university.edu", Role.FACULTY, null);

    @BeforeEach
    void setUp() {
        service = new ApplicationService(repository, historyRepository, recordRepository, remote,
                new EligibilityChecker(), driveDetailsService, publisher, CLOCK);
        when(repository.save(any(JobApplication.class))).thenAnswer(i -> {
            JobApplication a = i.getArgument(0);
            if (a.getApplicationId() == null) {
                a.setApplicationId(40);
            }
            return a;
        });
        when(remote.student(5)).thenReturn(TestData.verified());
        when(remote.drive(3)).thenReturn(TestData.drive());
        when(remote.myResume(7)).thenReturn(new ResumeDto(7, 5, "Java resume", "java.pdf"));
        when(recordRepository.findByStudentId(5)).thenReturn(Optional.empty());
    }

    private ApplyRequest request(Integer resumeId, String relocation, String city) {
        return new ApplyRequest(3, resumeId, List.of(new ApplyRequest.AnswerRequest(11, relocation),
                new ApplyRequest.AnswerRequest(12, city)));
    }

    private JobApplication application(ApplicationStatus status, int round) {
        JobApplication a = new JobApplication();
        a.setApplicationId(40);
        a.setStudentId(5);
        a.setDriveId(3);
        a.setCompanyName("Infosys");
        a.setJobRole("Systems Engineer");
        a.setJobType("FULL_TIME");
        a.setPackageLpa(6.5);
        a.setStatus(status);
        a.setCurrentRound(round);
        a.setCurrentRoundName(round == 0 ? null : List.of("Online test", "Technical interview", "HR interview").get(round - 1));
        a.setAppliedAt(LocalDateTime.of(2026, 12, 30, 10, 0));
        return a;
    }

    private ApplicationStatusChangedEvent lastEvent() {
        ArgumentCaptor<Object> e = ArgumentCaptor.forClass(Object.class);
        verify(publisher).publish(eq(Topics.APPLICATION_STATUS_CHANGED), eq(5), e.capture());
        return (ApplicationStatusChangedEvent) e.getValue();
    }

    private String reason(Runnable r) {
        return assertThrows(ResponseStatusException.class, r::run).getReason();
    }

    // ----------------------------------------------------------------- applying

    @Test
    void apply_storesSnapshotResumeAndAnswers_historyAndEvent() {
        ApplicationView v = service.apply(student, request(7, "Yes", "Pune"));

        assertEquals(ApplicationStatus.APPLIED, v.status());
        assertEquals("Applied", v.stage());
        assertEquals(0, v.currentRound());
        assertEquals("Java resume", v.resumeTitle());
        assertEquals(8.4, v.cgpa());
        assertEquals(88.0, v.tenthPercent());
        assertEquals(2, v.answers().size());
        assertEquals("Are you open to relocation?", v.answers().get(0).question());
        assertEquals("Pune", v.answers().get(1).answer());

        ArgumentCaptor<ApplicationHistory> h = ArgumentCaptor.forClass(ApplicationHistory.class);
        verify(historyRepository).save(h.capture());
        assertNull(h.getValue().getFromStage());
        assertEquals("Applied", h.getValue().getToStage());
        assertEquals("ravi@university.edu", h.getValue().getChangedBy());

        ApplicationStatusChangedEvent e = lastEvent();
        assertEquals("APPLIED", e.newStatus());
        assertEquals("Java resume", e.resumeTitle());
        assertEquals(3, e.totalRounds());
        // the placement record is created if the Kafka event was missed
        verify(recordRepository).save(any(PlacementRecord.class));
    }

    @Test
    void apply_twice_409() {
        when(repository.existsByStudentIdAndDriveId(5, 3)).thenReturn(true);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.apply(student, request(7, "Yes", null)));

        assertEquals(409, ex.getStatusCode().value());
    }

    @Test
    void apply_notEligible_400_withEveryReason() {
        when(remote.student(5)).thenReturn(TestData.student("PENDING", 6.0, 0));

        assertEquals("You are not eligible for this drive: your profile is not verified yet (status PENDING); "
                + "CGPA 6 is below the minimum 6.5", reason(() -> service.apply(student, request(7, "Yes", null))));
        verify(repository, never()).save(any());
    }

    @Test
    void apply_needsResume_andValidAnswers() {
        assertEquals("This drive needs a resume: choose one of your resumes or upload a new one",
                reason(() -> service.apply(student, request(null, "Yes", null))));
        assertEquals("Please answer: Are you open to relocation?",
                reason(() -> service.apply(student, request(7, " ", null))));
        assertEquals("Answer Yes or No to: Are you open to relocation?",
                reason(() -> service.apply(student, request(7, "Maybe", null))));
        assertEquals("Choose one of the options for: Preferred city",
                reason(() -> service.apply(student, request(7, "No", "Chennai"))));
        assertEquals("Unknown question id(s) for this drive: [99]",
                reason(() -> service.apply(student, new ApplyRequest(3, 7, List.of(
                        new ApplyRequest.AnswerRequest(11, "Yes"), new ApplyRequest.AnswerRequest(99, "x"))))));
        verify(repository, never()).save(any());
    }

    @Test
    void apply_placedStudent_dreamOfferRule() {
        PlacementRecord placed = new PlacementRecord(5, "Ravi", "R1", "CSE", 2027, null);
        placed.setPlaced(true);
        placed.setCompanyName("TCS");
        placed.setPackageLpa(7.0);
        when(recordRepository.findByStudentId(5)).thenReturn(Optional.of(placed));

        assertTrue(reason(() -> service.apply(student, request(7, "Yes", null)))
                .contains("you are already placed at TCS"));

        when(remote.drive(3)).thenReturn(TestData.drive(12.0, true));
        assertEquals(ApplicationStatus.APPLIED, service.apply(student, request(7, "Yes", null)).status());
    }

    // ----------------------------------------------------------------- one-click pipeline

    @Test
    void advance_appliedToRound1_thenRound2_thenRound3_thenSelected() {
        JobApplication a = application(ApplicationStatus.APPLIED, 0);
        when(repository.findById(40)).thenReturn(Optional.of(a));

        assertEquals("Round 1: Online test", service.advance(faculty, 40, "Good profile").stage());
        assertEquals("Round 2: Technical interview", service.advance(faculty, 40, null).stage());
        assertEquals("Round 3: HR interview", service.advance(faculty, 40, null).stage());
        ApplicationView selected = service.advance(faculty, 40, null);

        assertEquals(ApplicationStatus.SELECTED, selected.status());
        assertEquals(OfferStatus.PENDING, selected.offerStatus());
        assertEquals("Selected (offer)", selected.stage());

        ArgumentCaptor<ApplicationHistory> h = ArgumentCaptor.forClass(ApplicationHistory.class);
        verify(historyRepository, times(4)).save(h.capture());
        assertEquals("Applied", h.getAllValues().get(0).getFromStage());
        assertEquals("Round 1: Online test", h.getAllValues().get(0).getToStage());
        assertEquals("Good profile", h.getAllValues().get(0).getRemarks());
        assertEquals("faculty@university.edu", h.getAllValues().get(3).getChangedBy());

        ArgumentCaptor<Object> e = ArgumentCaptor.forClass(Object.class);
        verify(publisher, times(4)).publish(eq(Topics.APPLICATION_STATUS_CHANGED), eq(5), e.capture());
        ApplicationStatusChangedEvent round2 = (ApplicationStatusChangedEvent) e.getAllValues().get(1);
        assertEquals("IN_PROCESS", round2.newStatus());
        assertEquals(2, round2.roundNo());
        assertEquals("Technical interview", round2.roundName());
        assertEquals("Block C", round2.venue());
        assertEquals("SELECTED", ((ApplicationStatusChangedEvent) e.getAllValues().get(3)).newStatus());
    }

    @Test
    void advanceOrReject_finishedApplication_400() {
        when(repository.findById(40)).thenReturn(Optional.of(application(ApplicationStatus.REJECTED, 2)));

        assertEquals("Application 40 cannot move: it is Rejected", reason(() -> service.advance(faculty, 40, null)));
        assertEquals("Application 40 cannot be rejected: it is Rejected",
                reason(() -> service.reject(faculty, 40, null)));
    }

    @Test
    void reject_inRound2_keepsTheRoundForTheMail() {
        when(repository.findById(40)).thenReturn(Optional.of(application(ApplicationStatus.IN_PROCESS, 2)));

        assertEquals("Rejected", service.reject(faculty, 40, "Needs stronger DSA").stage());

        ApplicationStatusChangedEvent e = lastEvent();
        assertEquals("REJECTED", e.newStatus());
        assertEquals("Technical interview", e.roundName());
        assertEquals("Needs stronger DSA", e.remarks());
    }

    @Test
    void bulk_movesTheOnesThatCan_andReportsTheOthers() {
        JobApplication ok = application(ApplicationStatus.APPLIED, 0);
        JobApplication done = application(ApplicationStatus.WITHDRAWN, 0);
        done.setApplicationId(41);
        when(repository.findById(40)).thenReturn(Optional.of(ok));
        when(repository.findById(41)).thenReturn(Optional.of(done));
        when(repository.findById(42)).thenReturn(Optional.empty());

        BulkActionResult r = service.bulk(faculty, new BulkActionRequest(List.of(42, 40, 41, 40),
                BulkActionRequest.Action.ADVANCE, null));

        assertEquals(List.of(40), r.done());
        assertEquals(List.of(41, 42), r.failed().stream().map(BulkActionResult.Failure::applicationId).toList());
        assertEquals("Application not found with id 42", r.failed().get(1).reason());
        // the drive is read once for the whole batch
        verify(remote, times(1)).drive(3);
    }

    // ----------------------------------------------------------------- student actions

    @Test
    void acceptOffer_marksPlaced_declineDoesNot() {
        JobApplication a = application(ApplicationStatus.SELECTED, 3);
        a.setOfferStatus(OfferStatus.PENDING);
        when(repository.findById(40)).thenReturn(Optional.of(a));

        ApplicationView v = service.respondToOffer(student, 40, true);

        assertEquals(OfferStatus.ACCEPTED, v.offerStatus());
        assertEquals("Offer accepted", v.stage());
        ArgumentCaptor<PlacementRecord> r = ArgumentCaptor.forClass(PlacementRecord.class);
        verify(recordRepository).save(r.capture());
        assertTrue(r.getValue().isPlaced());
        assertEquals("Infosys", r.getValue().getCompanyName());
        assertEquals("OFFER_ACCEPTED", lastEvent().newStatus());

        assertEquals("There is no open offer on this application (Offer accepted)",
                reason(() -> service.respondToOffer(student, 40, false)));
    }

    @Test
    void someoneElsesOffer_403() {
        JobApplication a = application(ApplicationStatus.SELECTED, 3);
        a.setOfferStatus(OfferStatus.PENDING);
        when(repository.findById(40)).thenReturn(Optional.of(a));

        assertThrows(AccessDeniedException.class,
                () -> service.respondToOffer(new AuthUser("x@u.edu", Role.STUDENT, 6), 40, true));
    }

    @Test
    void withdraw_onlyBeforeShortlisting() {
        when(repository.findById(40)).thenReturn(Optional.of(application(ApplicationStatus.IN_PROCESS, 1)));
        assertEquals("You can withdraw only before you are shortlisted (this application is Round 1: Online test)",
                reason(() -> service.withdraw(student, 40)));

        when(repository.findById(40)).thenReturn(Optional.of(application(ApplicationStatus.APPLIED, 0)));
        assertEquals(ApplicationStatus.WITHDRAWN, service.withdraw(student, 40).status());
    }

    @Test
    void eligibility_returnsChecklistAndExistingApplication() {
        when(repository.findByStudentIdOrderByAppliedAtDesc(5)).thenReturn(List.of(application(ApplicationStatus.APPLIED, 0)));

        var v = service.eligibility(student, 3);

        assertTrue(v.eligible());
        assertEquals(40, v.applicationId());
        assertEquals("Applied", v.applicationStage());
    }
}
