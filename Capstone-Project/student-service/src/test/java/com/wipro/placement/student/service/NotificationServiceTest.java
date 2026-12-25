package com.wipro.placement.student.service;

import com.wipro.placement.student.TestProfiles;
import com.wipro.placement.student.entity.Branch;
import com.wipro.placement.student.entity.Notification;
import com.wipro.placement.student.entity.NotificationType;
import com.wipro.placement.student.entity.Student;
import com.wipro.placement.student.entity.VerificationStatus;
import com.wipro.placement.student.event.ApplicationStatusChangedEvent;
import com.wipro.placement.student.event.DrivePublishedEvent;
import com.wipro.placement.student.mail.MailService;
import com.wipro.placement.student.mail.MailTemplates;
import com.wipro.placement.student.repository.NotificationRepository;
import com.wipro.placement.student.repository.StudentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationRepository repository;

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private MailService mailService;

    @InjectMocks
    private NotificationService service;

    private ApplicationStatusChangedEvent event(String oldStatus, String newStatus, Integer roundNo, String roundName,
                                                String remarks) {
        return new ApplicationStatusChangedEvent(9, 4, 3, "Wipro", "Project Engineer", oldStatus, newStatus,
                roundNo, roundName, 3, LocalDate.of(2027, 1, 22), "Block C", 7.0, "Java resume", remarks,
                "faculty@university.edu", LocalDateTime.now());
    }

    private String savedMessage() {
        ArgumentCaptor<Notification> n = ArgumentCaptor.forClass(Notification.class);
        verify(repository).save(n.capture());
        return n.getValue().getMessage();
    }

    @Test
    @SuppressWarnings("unchecked")
    void drivePublished_notifiesAndMailsEveryEligibleVerifiedStudent_checking10thAnd12th() {
        DrivePublishedEvent e = new DrivePublishedEvent(3, "Infosys", "Systems Engineer", "FULL_TIME", 6.5,
                "Bengaluru", List.of("CSE", "IT"), 6.5, 0, 2027, 80.0, null, LocalDate.of(2027, 1, 10),
                LocalDateTime.now());
        Student good = TestProfiles.student(1, "a@university.edu");
        Student low10th = TestProfiles.student(4, "b@university.edu");
        low10th.setTenthPercent(70.0);
        when(studentRepository
                .findByVerificationStatusAndBranchInAndCgpaGreaterThanEqualAndBacklogsLessThanEqualAndGraduationYear(
                        VerificationStatus.VERIFIED, List.of(Branch.CSE, Branch.IT), 6.5, 0, 2027))
                .thenReturn(List.of(good, low10th));
        when(mailService.portalUrl()).thenReturn("http://localhost:5173");

        assertEquals(1, service.notifyEligibleStudents(e));

        ArgumentCaptor<List<Notification>> saved = ArgumentCaptor.forClass(List.class);
        verify(repository).saveAll(saved.capture());
        assertEquals(1, saved.getValue().size());
        assertEquals("New drive: Infosys - Systems Engineer (6.5 LPA, full-time). You are eligible. Apply by 10 Jan 2027.",
                saved.getValue().get(0).getMessage());
        assertEquals(NotificationType.DRIVE_PUBLISHED, saved.getValue().get(0).getType());
        verify(mailService).send(eq("a@university.edu"), any(MailTemplates.Mail.class));
        verify(mailService, never()).send(eq("b@university.edu"), any());
    }

    @Test
    void shortlisted_forRound1_notificationAndMail() {
        when(studentRepository.findById(4)).thenReturn(Optional.of(TestProfiles.student(4, "ravi@university.edu")));
        when(repository.save(any(Notification.class))).thenAnswer(i -> i.getArgument(0));
        when(mailService.portalUrl()).thenReturn("http://localhost:5173");

        service.notifyStatusChange(event("APPLIED", "IN_PROCESS", 1, "Online test", null));

        assertEquals("Good news! You are shortlisted for Wipro - Project Engineer. Next: Round 1 - Online test on 22 Jan 2027.",
                savedMessage());
        ArgumentCaptor<MailTemplates.Mail> mail = ArgumentCaptor.forClass(MailTemplates.Mail.class);
        verify(mailService).send(eq("ravi@university.edu"), mail.capture());
        assertEquals("Shortlisted: Wipro - Project Engineer", mail.getValue().subject());
        assertTrue(mail.getValue().text().contains("Round 1 of 3: Online test on 22 Jan 2027 at Block C."));
    }

    @Test
    void nextRound_andOffer_messages() {
        assertEquals("You cleared the previous round of Wipro - Project Engineer. Next: Round 2 - Technical interview on 22 Jan 2027.",
                NotificationService.message(event("IN_PROCESS", "IN_PROCESS", 2, "Technical interview", null)));
        assertEquals("Congratulations! You are SELECTED at Wipro - Project Engineer (7 LPA). Accept or decline the offer in My applications.",
                NotificationService.message(event("IN_PROCESS", "SELECTED", null, null, null)));
        assertEquals("You accepted the offer from Wipro - Project Engineer. Congratulations!",
                NotificationService.message(event("SELECTED", "OFFER_ACCEPTED", null, null, null)));
    }

    @Test
    void rejected_includesRoundAndRemarks() {
        assertEquals("Your application to Wipro - Project Engineer was not selected after Technical interview. "
                        + "Remarks: Needs stronger DSA",
                NotificationService.message(event("IN_PROCESS", "REJECTED", 2, "Technical interview",
                        "Needs stronger DSA")));
    }

    @Test
    void deletedStudent_noNotificationNoMail() {
        when(studentRepository.findById(4)).thenReturn(Optional.empty());

        service.notifyStatusChange(event(null, "APPLIED", null, null, null));

        verify(repository, never()).save(any());
        verify(mailService, never()).send(any(), any());
    }
}
