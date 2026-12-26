package com.wipro.placement.student.mail;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.Set;

// The e-mail settings from application.properties / wipro-local.properties (never a password in the code)
@Component
public class MailSettings {

    private static final Set<String> LOCAL_HOSTS = Set.of("localhost", "127.0.0.1", "::1");

    private final boolean enabled;
    private final String host;
    private final boolean auth;
    private final boolean passwordSet;
    private final String from;
    private final String senderName;
    private final String portalUrl;
    private final int maxRecipients;
    private final boolean signInAlerts;

    public MailSettings(@Value("${app.mail.enabled:true}") boolean enabled,
                        @Value("${spring.mail.host:smtp.gmail.com}") String host,
                        @Value("${spring.mail.properties.mail.smtp.auth:true}") boolean auth,
                        @Value("${spring.mail.password:}") String password,
                        @Value("${app.mail.from:}") String from,
                        @Value("${app.mail.sender-name:University Placement Cell}") String senderName,
                        @Value("${app.mail.portal-url:http://localhost:5173}") String portalUrl,
                        @Value("${app.mail.max-recipients:500}") int maxRecipients,
                        @Value("${app.mail.sign-in-alerts:true}") boolean signInAlerts) {
        this.enabled = enabled;
        this.host = host == null ? "" : host.trim();
        this.auth = auth;
        this.passwordSet = password != null && !password.isBlank();
        this.from = from == null ? "" : from.trim();
        this.senderName = senderName;
        this.portalUrl = portalUrl;
        this.maxRecipients = maxRecipients;
        this.signInAlerts = signInAlerts;
    }

    // an e-mail at every sign-in (MAIL_SIGN_IN_ALERTS=false switches it off)
    public boolean signInAlerts() {
        return signInAlerts;
    }

    // e-mails really go out only when switched on, with a sender and (for Gmail) the app password
    public boolean isOn() {
        return offReason() == null;
    }

    public String offReason() {
        if (!enabled) {
            return "E-mail is switched off (MAIL_ENABLED=false).";
        }
        if (from.isBlank()) {
            return "No sender address: set MAIL_USERNAME (the Gmail address).";
        }
        if (auth && !passwordSet) {
            return "The Google app password is missing: add MAIL_PASSWORD=<16-letter app password> to "
                    + "wipro-local.properties and restart student-service.";
        }
        return null;
    }

    // a real mail server (Gmail): test addresses such as name@example.com are never sent there
    public boolean realServer() {
        return !LOCAL_HOSTS.contains(host.toLowerCase(Locale.ROOT));
    }

    public String host() {
        return host;
    }

    public String from() {
        return from;
    }

    public String senderName() {
        return senderName;
    }

    public String portalUrl() {
        return portalUrl;
    }

    public int maxRecipients() {
        return maxRecipients;
    }
}
