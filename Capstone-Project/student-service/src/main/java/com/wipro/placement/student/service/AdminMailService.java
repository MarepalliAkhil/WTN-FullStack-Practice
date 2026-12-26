package com.wipro.placement.student.service;

import com.wipro.placement.student.dto.MailCampaignView;
import com.wipro.placement.student.dto.MailLogView;
import com.wipro.placement.student.dto.MailPreview;
import com.wipro.placement.student.dto.MailRequest;
import com.wipro.placement.student.dto.MailSendResult;
import com.wipro.placement.student.dto.MailStatusView;
import com.wipro.placement.student.dto.MailTestResult;
import com.wipro.placement.student.entity.AppUser;
import com.wipro.placement.student.entity.Branch;
import com.wipro.placement.student.entity.MailCampaign;
import com.wipro.placement.student.entity.MailStatus;
import com.wipro.placement.student.entity.Notification;
import com.wipro.placement.student.entity.NotificationType;
import com.wipro.placement.student.entity.Student;
import com.wipro.placement.student.exception.Errors;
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
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

// E-mails written by the ADMIN: choose the people, check who they are, send, and see the results
@Service
public class AdminMailService {

    // one person who gets the e-mail
    record Recipient(String email, String name, Integer studentId) {
    }

    private final StudentRepository studentRepository;
    private final AppUserRepository userRepository;
    private final MailCampaignRepository campaignRepository;
    private final MailLogRepository logRepository;
    private final NotificationRepository notificationRepository;
    private final MailService mailService;

    public AdminMailService(StudentRepository studentRepository, AppUserRepository userRepository,
                            MailCampaignRepository campaignRepository, MailLogRepository logRepository,
                            NotificationRepository notificationRepository, MailService mailService) {
        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
        this.campaignRepository = campaignRepository;
        this.logRepository = logRepository;
        this.notificationRepository = notificationRepository;
        this.mailService = mailService;
    }

    public MailStatusView status() {
        MailSettings s = mailService.settings();
        return new MailStatusView(s.isOn(), s.from(), s.host(), s.offReason(),
                logRepository.countByStatus(MailStatus.SENT), logRepository.countByStatus(MailStatus.FAILED),
                logRepository.countByStatus(MailStatus.NOT_SENT));
    }

    @Transactional(readOnly = true)
    public MailPreview preview(MailRequest r) {
        List<Recipient> people = recipients(r);
        MailSettings s = mailService.settings();
        int test = (int) people.stream().filter(p -> MailService.isTestAddress(p.email())).count();
        List<String> sample = people.stream().limit(5).map(p -> p.name() + " <" + p.email() + ">").toList();
        return new MailPreview(describe(r), people.size(), test, sample, s.isOn(), s.offReason(), s.maxRecipients());
    }

    // Saves the campaign, then (after the commit, in the background) sends one personal e-mail to each person.
    // Nobody sees the other addresses. Replies go to the admin who sent it.
    @Transactional
    public MailSendResult send(MailRequest r, AuthUser admin) {
        List<Recipient> people = recipients(r);
        if (people.isEmpty()) {
            throw Errors.badRequest("Nobody matches this choice, so no e-mail was sent");
        }
        int max = mailService.settings().maxRecipients();
        if (people.size() > max) {
            throw Errors.badRequest("This would e-mail " + people.size() + " people; the limit is " + max
                    + " at a time (Gmail allows about 500 e-mails a day). Choose a smaller group.");
        }
        MailCampaign campaign = campaignRepository.save(new MailCampaign(r.subject().trim(), r.message().trim(),
                describe(r), people.size(), r.alsoNotify(), admin.getEmail()));

        int notified = 0;
        if (r.alsoNotify()) {
            String text = "Message from the placement cell: " + r.subject().trim() + " - "
                    + r.message().trim().replaceAll("\\s+", " ");
            List<Notification> notes = people.stream().filter(p -> p.studentId() != null)
                    .map(p -> new Notification(p.studentId(), NotificationType.ANNOUNCEMENT,
                            text.length() > 500 ? text.substring(0, 497) + "..." : text))
                    .toList();
            notificationRepository.saveAll(notes);
            notified = notes.size();
        }
        for (Recipient p : people) {
            mailService.send(p.email(), MailTemplates.announcement(p.name(), r.subject(), r.message(),
                    mailService.portalUrl()), campaign.getCampaignId(), admin.getEmail());
        }
        boolean on = mailService.settings().isOn();
        String message = on
                ? "The e-mail is being sent to " + people.size() + (people.size() == 1 ? " person" : " people")
                        + ". The results appear below in a few seconds."
                : "Saved, but NOT sent: " + mailService.settings().offReason();
        return new MailSendResult(campaign.getCampaignId(), people.size(), notified, on, message);
    }

    // Sends one e-mail at once and says exactly what happened (Gmail's answer), to find e-mail problems
    public MailTestResult test(String to, AuthUser admin) {
        String address = to == null || to.isBlank() ? admin.getEmail() : to.trim();
        if (!address.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw Errors.badRequest("Enter a valid e-mail address");
        }
        MailStatus status = mailService.sendNow(address, MailTemplates.test(address, mailService.portalUrl()));
        String message = switch (status) {
            case SENT -> "Gmail accepted the test e-mail for " + address + ". Check that inbox (and Spam).";
            case NOT_SENT -> "Not sent: " + mailService.settings().offReason();
            case SKIPPED -> address + " is a test address (example.com): it can never receive e-mail.";
            case FAILED -> "Gmail did not accept it: " + mailService.lastError(address);
        };
        return new MailTestResult(address, status, message);
    }

    public List<MailCampaignView> campaigns() {
        List<MailCampaign> list = campaignRepository.findTop50ByOrderByCampaignIdDesc();
        Map<Integer, Map<MailStatus, Long>> counts = new HashMap<>();
        if (!list.isEmpty()) {
            for (Object[] row : logRepository.countByCampaign(list.stream().map(MailCampaign::getCampaignId).toList())) {
                counts.computeIfAbsent((Integer) row[0], k -> new EnumMap<>(MailStatus.class))
                        .put((MailStatus) row[1], (Long) row[2]);
            }
        }
        return list.stream().map(c -> {
            Map<MailStatus, Long> n = counts.getOrDefault(c.getCampaignId(), Map.of());
            return new MailCampaignView(c.getCampaignId(), c.getSubject(), c.getMessage(), c.getAudience(),
                    c.getRecipients(), c.isAlsoNotified(), c.getSentBy(), c.getCreatedAt(),
                    n.getOrDefault(MailStatus.SENT, 0L), n.getOrDefault(MailStatus.FAILED, 0L),
                    n.getOrDefault(MailStatus.NOT_SENT, 0L), n.getOrDefault(MailStatus.SKIPPED, 0L));
        }).toList();
    }

    public List<MailLogView> log(String to, Integer campaignId, int limit) {
        int size = Math.max(1, Math.min(limit, 500));
        if (campaignId != null) {
            return logRepository.findByCampaignIdOrderByMailIdDesc(campaignId).stream().map(MailLogView::of).toList();
        }
        if (to != null && !to.isBlank()) {
            return logRepository.findByToAddressIgnoreCaseOrderByMailIdDesc(to.trim(), PageRequest.of(0, size))
                    .stream().map(MailLogView::of).toList();
        }
        return logRepository.findAllByOrderByMailIdDesc(PageRequest.of(0, size)).stream().map(MailLogView::of).toList();
    }

    List<Recipient> recipients(MailRequest r) {
        List<Recipient> people = new ArrayList<>();
        switch (r.audience()) {
            case STUDENTS -> {
                boolean allBranches = r.branches() == null || r.branches().isEmpty();
                Collection<Branch> branches = allBranches ? List.of(Branch.values()) : r.branches();
                studentRepository.forMail(r.verificationStatus(), allBranches, branches, r.graduationYear())
                        .forEach(s -> people.add(of(s)));
            }
            case CHOSEN_STUDENTS -> {
                if (r.studentIds() == null || r.studentIds().isEmpty()) {
                    throw Errors.badRequest("Choose at least one student");
                }
                studentRepository.findAllById(r.studentIds()).forEach(s -> people.add(of(s)));
            }
            case STAFF -> {
                for (AppUser u : userRepository.findByRoleInOrderByEmailAsc(List.of(Role.FACULTY, Role.ADMIN))) {
                    people.add(new Recipient(u.getEmail(), u.getEmail(), null));
                }
            }
        }
        // one e-mail per address
        Map<String, Recipient> unique = new LinkedHashMap<>();
        people.forEach(p -> unique.putIfAbsent(p.email().toLowerCase(Locale.ROOT), p));
        return new ArrayList<>(unique.values());
    }

    private static Recipient of(Student s) {
        return new Recipient(s.getEmail(), s.getFullName(), s.getStudentId());
    }

    static String describe(MailRequest r) {
        if (r.audienceLabel() != null && !r.audienceLabel().isBlank()) {
            return r.audienceLabel().trim();
        }
        return switch (r.audience()) {
            case STAFF -> "All faculty / recruiters and admins";
            case CHOSEN_STUDENTS -> "Chosen students";
            case STUDENTS -> {
                String who = r.verificationStatus() == null ? "All students"
                        : switch (r.verificationStatus()) {
                            case VERIFIED -> "Verified students";
                            case PENDING -> "Students waiting for verification";
                            case REJECTED -> "Students whose profile was rejected";
                        };
                List<String> parts = new ArrayList<>();
                if (r.branches() != null && !r.branches().isEmpty()) {
                    parts.add(r.branches().stream().map(Enum::name).collect(Collectors.joining(", ")));
                }
                if (r.graduationYear() != null) {
                    parts.add("batch " + r.graduationYear());
                }
                yield parts.isEmpty() ? who : who + " (" + String.join("; ", parts) + ")";
            }
        };
    }
}
