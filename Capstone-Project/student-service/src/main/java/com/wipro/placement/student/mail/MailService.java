package com.wipro.placement.student.mail;

import com.wipro.placement.student.entity.MailLog;
import com.wipro.placement.student.entity.MailStatus;
import com.wipro.placement.student.repository.MailLogRepository;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.task.TaskExecutor;
import org.springframework.mail.MailAuthenticationException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Set;

// Sends e-mails to the real inbox of candidates and recruiters through Gmail SMTP.
//  * Sender: the main admin's Gmail address. The Google app password comes from wipro-local.properties
//    (MAIL_PASSWORD), never from the code. Without it nothing is sent and every mail is logged as NOT_SENT.
//  * A mail is sent only AFTER the database transaction commits, and in the background, so a slow or
//    unreachable mail server never slows down or breaks a request.
//  * Every mail is written to the mail log (E-mails page of the ADMIN) with its result.
@Service
public class MailService {

    private static final Logger log = LoggerFactory.getLogger(MailService.class);

    // reserved test domains (RFC 2606 / 6761): such an address can never receive mail
    private static final Set<String> TEST_DOMAINS = Set.of("example.com", "example.net", "example.org", "localhost");
    private static final Set<String> TEST_ENDINGS = Set.of(".example", ".test", ".invalid", ".localhost");

    private final JavaMailSender sender;
    private final TaskExecutor executor;
    private final MailLogRepository logRepository;
    private final MailSettings settings;

    public MailService(JavaMailSender sender, @Qualifier("applicationTaskExecutor") TaskExecutor executor,
                       MailLogRepository logRepository, MailSettings settings) {
        this.sender = sender;
        this.executor = executor;
        this.logRepository = logRepository;
        this.settings = settings;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void logStatus() {
        if (settings.isOn()) {
            log.info("E-mail is ON: sending through {} as {}", settings.host(), settings.from());
        } else {
            log.warn("E-mail is OFF. {}", settings.offReason());
        }
    }

    public MailSettings settings() {
        return settings;
    }

    public boolean signInAlerts() {
        return settings.signInAlerts();
    }

    // the address of the portal, used for the button in every mail
    public String portalUrl() {
        return settings.portalUrl();
    }

    // an automatic mail (welcome, verification, new drive, application update ...)
    public void send(String to, MailTemplates.Mail mail) {
        send(to, mail, null, null);
    }

    // campaignId: the admin's mail this belongs to (or null); replyTo: where replies go (or null)
    public void send(String to, MailTemplates.Mail mail, Integer campaignId, String replyTo) {
        if (to == null || to.isBlank()) {
            return;
        }
        Runnable task = () -> executor.execute(() -> deliver(to.trim(), mail, campaignId, replyTo));
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    task.run();
                }
            });
        } else {
            task.run();
        }
    }

    // Sends at once (not in the background) and says what happened: the admin's "Send a test e-mail" button
    public MailStatus sendNow(String to, MailTemplates.Mail mail) {
        return deliver(to.trim(), mail, null, null);
    }

    // the reason of the last failure for this address (shown after a test e-mail)
    public String lastError(String to) {
        return logRepository.findByToAddressIgnoreCaseOrderByMailIdDesc(to.trim(), org.springframework.data.domain.PageRequest.of(0, 1))
                .stream().findFirst().map(MailLog::getError).orElse(null);
    }

    // package-private so the unit test can call it directly
    MailStatus deliver(String to, MailTemplates.Mail mail, Integer campaignId, String replyTo) {
        if (!settings.isOn()) {
            return record(to, mail, campaignId, MailStatus.NOT_SENT, settings.offReason());
        }
        if (settings.realServer() && isTestAddress(to)) {
            return record(to, mail, campaignId, MailStatus.SKIPPED, "Test address: it cannot receive e-mail");
        }
        try {
            MimeMessage message = sender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, StandardCharsets.UTF_8.name());
            helper.setFrom(settings.from(), settings.senderName());
            helper.setTo(to);
            if (replyTo != null && !replyTo.isBlank()) {
                helper.setReplyTo(replyTo);
            }
            helper.setSubject(mail.subject());
            helper.setText(mail.text(), mail.html());
            sender.send(message);
            log.info("Mail sent to {}: {}", to, mail.subject());
            return record(to, mail, campaignId, MailStatus.SENT, null);
        } catch (Exception e) {
            log.warn("Mail to {} was not sent ({}): {}", to, mail.subject(), e.getMessage());
            return record(to, mail, campaignId, MailStatus.FAILED, reason(e));
        }
    }

    // a readable reason for the admin's mail log
    private String reason(Exception e) {
        String message = String.valueOf(e.getMessage());
        if (e instanceof MailAuthenticationException) {
            return "Gmail refused the sign-in: MAIL_PASSWORD must be a valid Google app password. (" + message + ")";
        }
        if (message.contains("MailConnectException") || message.contains("UnknownHost")
                || message.contains("Couldn't connect")) {
            return "Cannot reach the mail server " + settings.host() + ": check the internet connection. (" + message + ")";
        }
        return message;
    }

    private MailStatus record(String to, MailTemplates.Mail mail, Integer campaignId, MailStatus status,
                              String error) {
        try {
            logRepository.save(new MailLog(to, mail.subject(), campaignId, status, error));
        } catch (Exception e) {
            log.warn("Could not write the mail log: {}", e.getMessage());
        }
        return status;
    }

    public static boolean isTestAddress(String email) {
        int at = email == null ? -1 : email.lastIndexOf('@');
        if (at < 0) {
            return true;
        }
        String domain = email.substring(at + 1).trim().toLowerCase(Locale.ROOT);
        return TEST_DOMAINS.contains(domain) || TEST_DOMAINS.stream().anyMatch(d -> domain.endsWith("." + d))
                || TEST_ENDINGS.stream().anyMatch(domain::endsWith);
    }
}
