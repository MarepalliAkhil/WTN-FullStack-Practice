package com.wipro.placement.student.service;

import com.wipro.placement.student.dto.ProfileRequest;
import com.wipro.placement.student.dto.VerificationRequest;
import com.wipro.placement.student.entity.Branch;
import com.wipro.placement.student.entity.NotificationType;
import com.wipro.placement.student.entity.Student;
import com.wipro.placement.student.entity.VerificationStatus;
import com.wipro.placement.student.TestProfiles;
import com.wipro.placement.student.event.EventPublisher;
import com.wipro.placement.student.mail.MailService;
import com.wipro.placement.student.mail.MailTemplates;
import com.wipro.placement.student.repository.ResumeRepository;
import org.mockito.ArgumentCaptor;
import com.wipro.placement.student.event.StudentDeletedEvent;
import com.wipro.placement.student.event.Topics;
import com.wipro.placement.student.repository.AppUserRepository;
import com.wipro.placement.student.repository.NotificationRepository;
import com.wipro.placement.student.repository.StudentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository repository;

    @Mock
    private AppUserRepository userRepository;

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private NotificationService notificationService;

    @Mock
    private EventPublisher publisher;

    @Mock
    private ResumeRepository resumeRepository;

    @Mock
    private MailService mailService;

    @InjectMocks
    private StudentService service;

    private Student verifiedStudent() {
        Student s = TestProfiles.student(5, "ravi@university.edu");
        s.setVerificationStatus(VerificationStatus.VERIFIED);
        return s;
    }

    private ProfileRequest profile(double cgpa, String skills) {
        return TestProfiles.profile(cgpa, skills);
    }

    @Test
    void changingCgpa_sendsProfileBackToPending_andPublishesUpdate() {
        when(repository.findById(5)).thenReturn(Optional.of(verifiedStudent()));
        when(repository.save(any(Student.class))).thenAnswer(i -> i.getArgument(0));

        Student s = service.updateProfile(5, profile(9.1, "Java"));

        assertEquals(VerificationStatus.PENDING, s.getVerificationStatus());
        assertEquals(9.1, s.getCgpa());
        verify(publisher).publish(eq(Topics.STUDENT_UPDATED), eq(5), any());
    }

    @Test
    void changingOnlySkills_keepsVerified() {
        when(repository.findById(5)).thenReturn(Optional.of(verifiedStudent()));
        when(repository.save(any(Student.class))).thenAnswer(i -> i.getArgument(0));

        Student s = service.updateProfile(5, profile(8.4, "Java, Spring Boot, React"));

        assertEquals(VerificationStatus.VERIFIED, s.getVerificationStatus());
        assertEquals("Java, Spring Boot, React", s.getSkills());
    }

    @Test
    void reject_storesRemarks_andNotifiesStudent() {
        Student s = verifiedStudent();
        s.setVerificationStatus(VerificationStatus.PENDING);
        when(repository.findById(5)).thenReturn(Optional.of(s));
        when(repository.save(any(Student.class))).thenAnswer(i -> i.getArgument(0));

        Student saved = service.verify(5, new VerificationRequest(VerificationStatus.REJECTED, " CGPA does not match the memo "));

        assertEquals(VerificationStatus.REJECTED, saved.getVerificationStatus());
        assertEquals("CGPA does not match the memo", saved.getVerificationRemarks());
        verify(notificationService).create(5, NotificationType.PROFILE_VERIFICATION,
                "Your placement profile was REJECTED. Remarks: CGPA does not match the memo. Please correct your profile.");
        ArgumentCaptor<MailTemplates.Mail> mail = ArgumentCaptor.forClass(MailTemplates.Mail.class);
        verify(mailService).send(eq("ravi@university.edu"), mail.capture());
        assertEquals("Your placement profile needs changes", mail.getValue().subject());
    }

    @Test
    void reject_withoutRemarks_400() {
        when(repository.findById(5)).thenReturn(Optional.of(verifiedStudent()));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.verify(5, new VerificationRequest(VerificationStatus.REJECTED, " ")));

        assertEquals(400, ex.getStatusCode().value());
        verify(repository, never()).save(any());
    }

    @Test
    void changingTenthPercent_sendsProfileBackToPending() {
        when(repository.findById(5)).thenReturn(Optional.of(verifiedStudent()));
        when(repository.save(any(Student.class))).thenAnswer(i -> i.getArgument(0));
        ProfileRequest r = new ProfileRequest("Ravi Kumar", "9876543210", Branch.CSE, 2027, 8.4, 0, 95.0, 91.0,
                "Java", "", "", "");

        Student s = service.updateProfile(5, r);

        assertEquals(VerificationStatus.PENDING, s.getVerificationStatus());
        assertEquals(StudentService.REVERIFY, s.getVerificationRemarks());
    }

    @Test
    void delete_removesLoginAndNotifications_andTellsApplicationService() {
        when(repository.findById(5)).thenReturn(Optional.of(verifiedStudent()));

        service.delete(5);

        verify(userRepository).deleteByStudentId(5);
        verify(notificationRepository).deleteByStudentId(5);
        verify(resumeRepository).deleteByStudentId(5);
        verify(repository).deleteById(5);
        verify(publisher).publish(eq(Topics.STUDENT_DELETED), eq(5), any(StudentDeletedEvent.class));
    }

    @Test
    void register_publishesStudentRegistered() {
        Student s = verifiedStudent();
        when(repository.save(s)).thenReturn(s);

        service.register(s);

        assertEquals(VerificationStatus.PENDING, s.getVerificationStatus());
        verify(publisher).publish(eq(Topics.STUDENT_REGISTERED), eq(5), any());
        // the welcome e-mail
        verify(mailService).send(eq("ravi@university.edu"), any(MailTemplates.Mail.class));
    }

    @Test
    void missingStudent_404_andNothingDeleted() {
        when(repository.findById(99)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.delete(99));

        assertEquals(404, ex.getStatusCode().value());
        verify(repository, never()).deleteById(anyInt());
        assertInstanceOf(ResponseStatusException.class, ex);
    }
}
