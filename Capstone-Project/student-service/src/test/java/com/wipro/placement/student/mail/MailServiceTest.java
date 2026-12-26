package com.wipro.placement.student.mail;

import com.wipro.placement.student.entity.MailLog;
import com.wipro.placement.student.entity.MailStatus;
import com.wipro.placement.student.repository.MailLogRepository;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.core.task.SyncTaskExecutor;
import org.springframework.mail.MailAuthenticationException;
import org.springframework.mail.javamail.JavaMailSender;

import java.time.LocalDate;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MailServiceTest {

    private static final String ADMIN = "akhimarepalli666@gmail.com";

    private final JavaMailSender sender = mock(JavaMailSender.class);
    private final MailLogRepository logRepository = mock(MailLogRepository.class);

    // Gmail settings; passwordSet=false means MAIL_PASSWORD (the Google app password) is missing
    private static MailSettings gmail(boolean passwordSet) {
        return new MailSettings(true, "smtp.gmail.com", true, passwordSet ? "app-password-for-test" : "",
                ADMIN, "University Placement Cell", "http://localhost:5173", 500, true);
    }

    private MailService service(MailSettings settings) {
        when(sender.createMimeMessage()).thenReturn(new MimeMessage(Session.getInstance(new Properties())));
        return new MailService(sender, new SyncTaskExecutor(), logRepository, settings);
    }

    private MailLog logged() {
        ArgumentCaptor<MailLog> log = ArgumentCaptor.forClass(MailLog.class);
        verify(logRepository).save(log.capture());
        return log.getValue();
    }

    @Test
    void sendsFromTheAdminsGmail_toTheRealInbox_andLogsIt() throws Exception {
        service(gmail(true)).send("ravi.kumar@gmail.com", MailTemplates.welcome("Ravi Kumar", "http://localhost:5173"));

        ArgumentCaptor<MimeMessage> m = ArgumentCaptor.forClass(MimeMessage.class);
        verify(sender).send(m.capture());
        assertEquals("Welcome to the University Placement Portal", m.getValue().getSubject());
        assertEquals("ravi.kumar@gmail.com", m.getValue().getAllRecipients()[0].toString());
        assertTrue(m.getValue().getFrom()[0].toString().contains(ADMIN));
        assertEquals(MailStatus.SENT, logged().getStatus());
    }

    @Test
    void adminMail_repliesGoToTheAdmin() throws Exception {
        service(gmail(true)).send("ravi.kumar@gmail.com", MailTemplates.announcement("Ravi", "Talk on Monday",
                "Line one\n\nLine two", "http://localhost:5173"), 7, ADMIN);

        ArgumentCaptor<MimeMessage> m = ArgumentCaptor.forClass(MimeMessage.class);
        verify(sender).send(m.capture());
        assertEquals(ADMIN, m.getValue().getReplyTo()[0].toString());
        assertEquals(7, logged().getCampaignId());
    }

    @Test
    void noAppPassword_nothingIsSent_butItIsLoggedAsNotSent() {
        assertFalse(gmail(false).isOn());
        service(gmail(false)).send("ravi.kumar@gmail.com", MailTemplates.welcome("Ravi", "http://localhost:5173"));

        verify(sender, never()).send(any(MimeMessage.class));
        MailLog log = logged();
        assertEquals(MailStatus.NOT_SENT, log.getStatus());
        assertTrue(log.getError().contains("MAIL_PASSWORD"));
    }

    @Test
    void testAddresses_areNeverSentToGmail() {
        service(gmail(true)).send("ananya.reddy@example.com", MailTemplates.welcome("Ananya", "http://localhost:5173"));

        verify(sender, never()).send(any(MimeMessage.class));
        assertEquals(MailStatus.SKIPPED, logged().getStatus());
        assertTrue(MailService.isTestAddress("x@example.org"));
        assertTrue(MailService.isTestAddress("x@mail.test"));
        assertFalse(MailService.isTestAddress("akhimarepalli666@gmail.com"));
        assertFalse(MailService.isTestAddress("2300032442@kluniversity.in"));
    }

    @Test
    void wrongAppPassword_isOnlyLogged_asFailed() {
        MailService service = service(gmail(true));
        doThrow(new MailAuthenticationException("535 Username and Password not accepted"))
                .when(sender).send(any(MimeMessage.class));

        assertDoesNotThrow(() -> service.send("ravi.kumar@gmail.com",
                MailTemplates.welcome("Ravi", "http://localhost:5173")));
        MailLog log = logged();
        assertEquals(MailStatus.FAILED, log.getStatus());
        assertTrue(log.getError().contains("535"));
        assertTrue(log.getError().startsWith("Gmail refused the sign-in"));
    }

    @Test
    void templates_escapeHtml_andDescribeTheRound() {
        MailTemplates.Mail m = MailTemplates.applicationUpdate("<Ravi>", "TCS", "Developer", "IN_PROCESS", 2,
                "Technical interview", 3, LocalDate.of(2027, 1, 22), "Block C", "4 LPA", null, null,
                "http://localhost:5173");

        assertEquals("Next round: TCS - Developer", m.subject());
        assertTrue(m.html().contains("&lt;Ravi&gt;"));
        assertTrue(m.text().contains("Round 2 of 3: Technical interview on 22 Jan 2027 at Block C."));

        MailTemplates.Mail offer = MailTemplates.applicationUpdate("Ravi", "TCS", "Developer", "SELECTED", null,
                null, null, null, null, "4 LPA", null, null, "http://localhost:5173");
        assertEquals("Offer: TCS - Developer", offer.subject());
        assertTrue(offer.text().contains("ACCEPT or DECLINE"));
    }

    @Test
    void announcement_keepsParagraphs_escapesHtml_andAllowsReplies() {
        MailTemplates.Mail m = MailTemplates.announcement("Ravi", " Pre-placement talk ",
                "Hall <B>, 10:00\nBring your ID.\n\nAll the best!", "http://localhost:5173");

        assertEquals("Pre-placement talk", m.subject());
        assertTrue(m.html().contains("<p>Hall &lt;B&gt;, 10:00<br>Bring your ID.</p><p>All the best!</p>"));
        assertTrue(m.text().contains("You can reply to this e-mail."));
        assertNull(gmail(true).offReason());
    }
}
