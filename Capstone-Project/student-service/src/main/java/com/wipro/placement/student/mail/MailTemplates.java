package com.wipro.placement.student.mail;

import org.springframework.web.util.HtmlUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

// The text of every e-mail sent to candidates. Each mail has a plain-text and an HTML version.
public final class MailTemplates {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH);

    public record Mail(String subject, String text, String html) {
    }

    private MailTemplates() {
    }

    public static Mail welcome(String name, String portalUrl) {
        return build("Welcome to the University Placement Portal", name, List.of(
                "Your placement profile has been created.",
                "Next step: upload your resume(s) in the portal. The placement cell will verify your profile; "
                        + "after that you can apply to the drives you are eligible for."), portalUrl);
    }

    // to every FACULTY / RECRUITER and ADMIN: a new student is waiting for verification
    public static Mail newRegistration(String staffEmail, String studentName, String rollNumber, String branch,
                                       Integer year, String portalUrl) {
        return build("New registration: " + studentName + " (" + rollNumber + ")", staffEmail, List.of(
                studentName + " (" + rollNumber + ", " + branch + ", batch " + year + ") registered on the placement portal.",
                "The profile is waiting for verification: open Students, check the details and verify or reject it."),
                portalUrl);
    }

    // security e-mails to any account (student, recruiter or admin)
    public static Mail signIn(String name, String role, LocalDateTime when, String portalUrl) {
        return build("New sign-in to your placement portal account", name, List.of(
                "You signed in to the University Placement Portal as " + role + " on "
                        + when.format(DateTimeFormatter.ofPattern("d MMM yyyy 'at' HH:mm", Locale.ENGLISH)) + ".",
                "If this was not you, change your password at once (Settings) and tell the placement cell."), portalUrl);
    }

    public static Mail passwordChanged(String name, LocalDateTime when, String portalUrl) {
        return build("Your password was changed", name, List.of(
                "The password of your placement portal account was changed on "
                        + when.format(DateTimeFormatter.ofPattern("d MMM yyyy 'at' HH:mm", Locale.ENGLISH)) + ".",
                "If you did not do this, contact the placement cell at once."), portalUrl);
    }

    // the admin's "Send a test e-mail" button
    public static Mail test(String to, String portalUrl) {
        return build("Test e-mail from the University Placement Portal", to, List.of(
                "This test e-mail shows that sending works: e-mails from the portal reach this inbox.",
                "If it is in Spam, mark it as 'Not spam' so the next ones arrive in the inbox."), portalUrl);
    }

    public static Mail verification(String name, boolean verified, String remarks, String portalUrl) {
        List<String> lines = new ArrayList<>();
        if (verified) {
            lines.add("Your placement profile is now VERIFIED.");
            lines.add("You can apply to every open drive you are eligible for.");
        } else {
            lines.add("Your placement profile was REJECTED by the placement cell.");
            lines.add("Remarks: " + (remarks == null ? "-" : remarks));
            lines.add("Please correct your profile; it will be checked again.");
        }
        return build(verified ? "Your placement profile is verified" : "Your placement profile needs changes",
                name, lines, portalUrl);
    }

    public static Mail newDrive(String name, String company, String role, String jobType, String packageText,
                                String location, LocalDate lastDate, String portalUrl) {
        return build("New drive: " + company + " - " + role, name, List.of(
                company + " is hiring for " + role + " (" + jobType + ").",
                "Package: " + packageText + (location == null ? "" : ", location: " + location) + ".",
                "You meet the eligibility rules. Apply by " + DATE.format(lastDate) + "."), portalUrl);
    }

    public static Mail applicationUpdate(String name, String company, String role, String newStatus,
                                         Integer roundNo, String roundName, Integer totalRounds,
                                         LocalDate roundDate, String venue, String packageText, String remarks,
                                         String resumeTitle, String portalUrl) {
        String job = company + " - " + role;
        List<String> lines = new ArrayList<>();
        String subject;
        switch (newStatus) {
            case "APPLIED" -> {
                subject = "Application received: " + job;
                lines.add("We received your application to " + job + ".");
                if (resumeTitle != null) {
                    lines.add("Resume submitted: " + resumeTitle + ".");
                }
                lines.add("You will get an e-mail at every step of the selection process.");
            }
            case "IN_PROCESS" -> {
                subject = (roundNo != null && roundNo == 1 ? "Shortlisted: " : "Next round: ") + job;
                lines.add(roundNo != null && roundNo == 1
                        ? "Good news! You are shortlisted for " + job + "."
                        : "Congratulations, you cleared the previous round of " + job + ".");
                String round = "Round " + roundNo + (totalRounds == null ? "" : " of " + totalRounds)
                        + ": " + roundName;
                if (roundDate != null) {
                    round += " on " + DATE.format(roundDate);
                }
                if (venue != null) {
                    round += " at " + venue;
                }
                lines.add(round + ".");
            }
            case "SELECTED" -> {
                subject = "Offer: " + job;
                lines.add("Congratulations! You are SELECTED for " + job + " (" + packageText + ").");
                lines.add("Please log in and ACCEPT or DECLINE the offer.");
            }
            case "REJECTED" -> {
                subject = "Application update: " + job;
                lines.add("Thank you for applying to " + job + ". Unfortunately you were not selected"
                        + (roundName == null ? "" : " after " + roundName) + ".");
                lines.add("Keep applying: new drives are published regularly.");
            }
            case "WITHDRAWN" -> {
                subject = "Application withdrawn: " + job;
                lines.add("You withdrew your application to " + job + ".");
            }
            case "OFFER_ACCEPTED" -> {
                subject = "Offer accepted: " + job;
                lines.add("You accepted the offer from " + job + " (" + packageText + "). Congratulations!");
                lines.add("The placement cell has marked you as placed.");
            }
            case "OFFER_DECLINED" -> {
                subject = "Offer declined: " + job;
                lines.add("You declined the offer from " + job + ".");
            }
            default -> {
                subject = "Application update: " + job;
                lines.add("Your application to " + job + " is now " + newStatus + ".");
            }
        }
        if (remarks != null && !remarks.isBlank() && !"APPLIED".equals(newStatus)) {
            lines.add("Remarks: " + remarks.trim());
        }
        return build(subject, name, lines, portalUrl);
    }

    // a mail written by the ADMIN on the E-mails page; replies go to the admin
    public static Mail announcement(String name, String subject, String message, String portalUrl) {
        List<String> paragraphs = new ArrayList<>();
        for (String p : message.trim().split("\\R\\s*\\R")) { // a blank line starts a new paragraph
            if (!p.isBlank()) {
                paragraphs.add(p.strip());
            }
        }
        return build(subject.trim(), name, paragraphs, portalUrl, true);
    }

    // to a new FACULTY / RECRUITER or ADMIN account; the password is never sent by e-mail
    public static Mail staffAccount(String email, String role, String portalUrl) {
        boolean admin = "ADMIN".equals(role);
        return build("Your account on the University Placement Portal", email, List.of(
                "The placement cell created " + (admin ? "an ADMIN (placement officer)" : "a faculty / recruiter")
                        + " account for you: " + email + ".",
                "Your password is given to you by the placement officer (it is never sent by e-mail). "
                        + "Please change it after the first sign-in (Settings).",
                admin ? "You can manage students, companies, drives, accounts and e-mails."
                        : "You can verify student profiles, follow the drives and move candidates to the next round."),
                portalUrl);
    }

    static Mail build(String subject, String name, List<String> lines, String portalUrl) {
        return build(subject, name, lines, portalUrl, false);
    }

    static Mail build(String subject, String name, List<String> lines, String portalUrl, boolean replyAllowed) {
        String footer = replyAllowed ? "You can reply to this e-mail." : "This is an automatic e-mail. Please do not reply.";
        StringBuilder text = new StringBuilder("Dear " + name + ",\n\n");
        lines.forEach(l -> text.append(l).append(replyAllowed ? "\n\n" : "\n"));
        text.append("\nOpen the placement portal: ").append(portalUrl)
                .append("\n\nRegards,\nUniversity Placement Cell\n(").append(footer).append(")\n");

        StringBuilder html = new StringBuilder()
                .append("<div style=\"font-family:Segoe UI,Arial,sans-serif;max-width:560px;margin:auto;"
                        + "border:1px solid #d9dee8;border-radius:8px;overflow:hidden\">")
                .append("<div style=\"background:#14213d;color:#fff;padding:14px 20px;font-size:17px\">"
                        + "University Placement Cell</div>")
                .append("<div style=\"padding:20px;color:#1f2937;font-size:15px;line-height:1.5\">")
                .append("<p>Dear ").append(esc(name)).append(",</p>");
        // line breaks inside a paragraph are kept
        lines.forEach(l -> html.append("<p>").append(esc(l).replace("\n", "<br>")).append("</p>"));
        html.append("<p><a href=\"").append(esc(portalUrl)).append("\" style=\"display:inline-block;background:#fca311;"
                        + "color:#14213d;padding:9px 16px;border-radius:6px;text-decoration:none;font-weight:600\">"
                        + "Open the placement portal</a></p>")
                .append("<p style=\"color:#6b7280;font-size:13px\">Regards,<br>University Placement Cell<br>"
                        + footer + "</p></div></div>");
        return new Mail(subject, text.toString(), html.toString());
    }

    private static String esc(String s) {
        return HtmlUtils.htmlEscape(s == null ? "" : s);
    }
}
