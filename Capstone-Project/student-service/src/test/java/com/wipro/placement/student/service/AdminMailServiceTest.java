package com.wipro.placement.student.service;

import com.wipro.placement.student.dto.MailPreview;
import com.wipro.placement.student.dto.MailRequest;
import com.wipro.placement.student.dto.MailRequest.Audience;
import com.wipro.placement.student.dto.MailSendResult;
import com.wipro.placement.student.entity.AppUser;
import com.wipro.placement.student.entity.Branch;
import com.wipro.placement.student.entity.MailCampaign;
import com.wipro.placement.student.entity.Notification;
import com.wipro.placement.student.entity.NotificationType;
import com.wipro.placement.student.entity.Student;
import com.wipro.placement.student.entity.VerificationStatus;
import com.wipro.placement.student.mail.MailService;
import com.wipro.placement.student.mail.MailSettings;
import com.wipro.placement.student.mail.MailTemplates;
import com.wipro.placement.student.repository.AppUserRepository;
import com.wipro.placement.student.repository.MailCampaignRepository;
import com.wipro.placement.student.repository.MailLogRepository;
import com.wipro.placement.student.repository.NotificationRepository;
import com.wipro.placement.student.repository.StudentRepository;
import com.wipro.placement.student.security.AuthUser;
import com.wipro.placement.student.security.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AdminMailServiceTest {

    private static final AuthUser ADMIN = new AuthUser("akhimarepalli666@gmail.com", Role.ADMIN, null);

    @Mock
    private StudentRepository studentRepository;
    @Mock
    private AppUserRepository userRepository;
    @Mock
    private MailCampaignRepository campaignRepository;
    @Mock
    private MailLogRepository logRepository;
    @Mock
    private NotificationRepository notificationRepository;
    @Mock
    private MailService mailService;

    @InjectMocks
    private AdminMailService service;

    @BeforeEach
    void gmailIsOn() {
        when(mailService.settings()).thenReturn(new MailSettings(true, "smtp.gmail.com", true, "app-password",
                ADMIN.getEmail(), "University Placement Cell", "http://localhost:5173", 3, true));
        when(mailService.portalUrl()).thenReturn("http://localhost:5173");
        when(campaignRepository.save(any(MailCampaign.class))).thenAnswer(i -> {
            MailCampaign c = i.getArgument(0);
            ReflectionTestUtils.setField(c, "campaignId", 9);
            return c;
        });
    }

    private static Student student(int id, String name, String email) {
        Student s = new Student();
        s.setStudentId(id);
        s.setFullName(name);
        s.setEmail(email);
        s.setBranch(Branch.CSE);
        return s;
    }

    private static MailRequest request(Audience audience, VerificationStatus status, List<Branch> branches,
                                       List<Integer> ids, boolean notify) {
        return new MailRequest(audience, status, branches, 2027, ids, "Pre-placement talk",
                "Monday 10:00, seminar hall.", notify, null);
    }

    @Test
    void preview_verifiedCseStudents_describesTheGroup_andCountsTestAddresses() {
        when(studentRepository.forMail(VerificationStatus.VERIFIED, false, List.of(Branch.CSE), 2027)).thenReturn(List.of(
                student(1, "Ravi", "ravi@gmail.com"), student(2, "Ananya", "ananya.reddy@example.com")));

        MailPreview p = service.preview(request(Audience.STUDENTS, VerificationStatus.VERIFIED, List.of(Branch.CSE), null, false));

        assertEquals("Verified students (CSE; batch 2027)", p.audience());
        assertEquals(2, p.recipients());
        assertEquals(1, p.testAddresses());
        assertEquals("Ravi <ravi@gmail.com>", p.sample().get(0));
    }

    @Test
    void send_onePersonalMailEach_repliesToTheAdmin_andNotifiesStudents() {
        when(studentRepository.findAllById(List.of(1, 2))).thenReturn(List.of(
                student(1, "Ravi", "ravi@gmail.com"), student(2, "Priya", "priya@gmail.com")));

        MailSendResult result = service.send(request(Audience.CHOSEN_STUDENTS, null, null, List.of(1, 2), true), ADMIN);

        assertEquals(9, result.campaignId());
        assertEquals(2, result.recipients());
        assertEquals(2, result.notified());
        verify(mailService).send(eq("ravi@gmail.com"), any(MailTemplates.Mail.class), eq(9), eq(ADMIN.getEmail()));
        verify(mailService).send(eq("priya@gmail.com"), any(MailTemplates.Mail.class), eq(9), eq(ADMIN.getEmail()));
        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<Notification>> notes = ArgumentCaptor.forClass(List.class);
        verify(notificationRepository).saveAll(notes.capture());
        assertEquals(NotificationType.ANNOUNCEMENT, notes.getValue().get(0).getType());
    }

    @Test
    void staff_getTheMailOnce_perAddress() {
        when(userRepository.findByRoleInOrderByEmailAsc(anyList())).thenReturn(List.of(
                new AppUser("recruiter@gmail.com", "h", Role.FACULTY, null),
                new AppUser("RECRUITER@gmail.com", "h", Role.FACULTY, null),
                new AppUser("akhimarepalli666@gmail.com", "h", Role.ADMIN, null)));

        MailSendResult result = service.send(request(Audience.STAFF, null, null, null, true), ADMIN);

        assertEquals(2, result.recipients());
        assertEquals(0, result.notified()); // notifications are only for students
        verify(mailService, times(2)).send(any(), any(MailTemplates.Mail.class), eq(9), any());
    }

    @Test
    void tooManyPeople_orNobody_nothingIsSent() {
        when(studentRepository.forMail(any(), anyBoolean(), any(), any())).thenReturn(List.of(
                student(1, "A", "a@gmail.com"), student(2, "B", "b@gmail.com"), student(3, "C", "c@gmail.com"),
                student(4, "D", "d@gmail.com")));
        ResponseStatusException tooMany = assertThrows(ResponseStatusException.class,
                () -> service.send(request(Audience.STUDENTS, null, null, null, false), ADMIN));
        assertTrue(tooMany.getReason().contains("the limit is 3"));

        when(studentRepository.forMail(any(), anyBoolean(), any(), any())).thenReturn(List.of());
        assertThrows(ResponseStatusException.class,
                () -> service.send(request(Audience.STUDENTS, null, null, null, false), ADMIN));
        verify(campaignRepository, never()).save(any());
    }

    @Test
    void testEmail_toTheAdmin_reportsGmailsAnswer() {
        when(mailService.sendNow(eq(ADMIN.getEmail()), any(MailTemplates.Mail.class)))
                .thenReturn(com.wipro.placement.student.entity.MailStatus.SENT);
        assertTrue(service.test(null, ADMIN).message().startsWith("Gmail accepted the test e-mail for akhimarepalli666@gmail.com"));

        when(mailService.sendNow(eq("x@gmail.com"), any(MailTemplates.Mail.class)))
                .thenReturn(com.wipro.placement.student.entity.MailStatus.FAILED);
        when(mailService.lastError("x@gmail.com")).thenReturn("Gmail refused the sign-in: MAIL_PASSWORD must be a valid Google app password.");
        assertTrue(service.test(" x@gmail.com ", ADMIN).message().contains("MAIL_PASSWORD must be a valid Google app password"));

        assertThrows(ResponseStatusException.class, () -> service.test("not-an-email", ADMIN));
    }
}
