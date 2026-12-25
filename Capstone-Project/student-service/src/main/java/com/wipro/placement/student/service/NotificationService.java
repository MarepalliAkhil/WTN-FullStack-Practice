package com.wipro.placement.student.service;

import com.wipro.placement.student.entity.Branch;
import com.wipro.placement.student.entity.Notification;
import com.wipro.placement.student.entity.NotificationType;
import com.wipro.placement.student.entity.Student;
import com.wipro.placement.student.entity.VerificationStatus;
import com.wipro.placement.student.event.ApplicationStatusChangedEvent;
import com.wipro.placement.student.event.DrivePublishedEvent;
import com.wipro.placement.student.exception.Errors;
import com.wipro.placement.student.mail.MailService;
import com.wipro.placement.student.mail.MailTemplates;
import com.wipro.placement.student.repository.NotificationRepository;
import com.wipro.placement.student.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

// Dashboard notifications and the matching e-mails to candidates
@Service
public class NotificationService {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH);

    private final NotificationRepository repository;
    private final StudentRepository studentRepository;
    private final MailService mailService;

    public NotificationService(NotificationRepository repository, StudentRepository studentRepository,
                               MailService mailService) {
        this.repository = repository;
        this.studentRepository = studentRepository;
        this.mailService = mailService;
    }

    public Notification create(Integer studentId, NotificationType type, String message) {
        return repository.save(new Notification(studentId, type, message));
    }

    public List<Notification> forStudent(Integer studentId) {
        return repository.findByStudentIdOrderByCreatedAtDescNotificationIdDesc(studentId);
    }

    @Transactional
    public Notification markRead(int notificationId, Integer studentId) {
        Notification n = repository.findById(notificationId)
                .filter(x -> x.getStudentId().equals(studentId)) // only your own notifications
                .orElseThrow(() -> Errors.notFound("Notification not found with id " + notificationId));
        n.setReadFlag(true);
        return repository.save(n);
    }

    @Transactional
    public int markAllRead(Integer studentId) {
        List<Notification> unread = forStudent(studentId).stream().filter(n -> !n.isReadFlag()).toList();
        unread.forEach(n -> n.setReadFlag(true));
        repository.saveAll(unread);
        return unread.size();
    }

    // drive-published: notify and e-mail every VERIFIED student who meets the drive's rules
    @Transactional
    public int notifyEligibleStudents(DrivePublishedEvent e) {
        List<Branch> branches = e.branches().stream().map(Branch::valueOf).toList();
        List<Student> eligible = studentRepository
                .findByVerificationStatusAndBranchInAndCgpaGreaterThanEqualAndBacklogsLessThanEqualAndGraduationYear(
                        VerificationStatus.VERIFIED, branches, e.minCgpa(), e.maxBacklogs(), e.graduationYear())
                .stream()
                .filter(s -> meets(e.minTenthPercent(), s.getTenthPercent()))
                .filter(s -> meets(e.minTwelfthPercent(), s.getTwelfthPercent()))
                .toList();
        String jobType = jobType(e.jobType());
        String message = "New drive: " + e.companyName() + " - " + e.jobRole() + " (" + lpa(e.packageLpa()) + ", "
                + jobType + "). You are eligible. Apply by " + DATE.format(e.lastDateToApply()) + ".";
        repository.saveAll(eligible.stream()
                .map(s -> new Notification(s.getStudentId(), NotificationType.DRIVE_PUBLISHED, message)).toList());
        eligible.forEach(s -> mailService.send(s.getEmail(), MailTemplates.newDrive(s.getFullName(),
                e.companyName(), e.jobRole(), jobType, lpa(e.packageLpa()), e.jobLocation(), e.lastDateToApply(),
                mailService.portalUrl())));
        return eligible.size();
    }

    // application-status-changed: notify and e-mail the student
    public void notifyStatusChange(ApplicationStatusChangedEvent e) {
        Optional<Student> student = studentRepository.findById(e.studentId());
        if (student.isEmpty()) {
            return; // the student was deleted meanwhile
        }
        create(e.studentId(), NotificationType.APPLICATION_STATUS, message(e));
        Student s = student.get();
        mailService.send(s.getEmail(), MailTemplates.applicationUpdate(s.getFullName(), e.companyName(),
                e.jobRole(), e.newStatus(), e.roundNo(), e.roundName(), e.totalRounds(), e.roundDate(), e.venue(),
                lpa(e.packageLpa()), e.remarks(), e.resumeTitle(), mailService.portalUrl()));
    }

    static String message(ApplicationStatusChangedEvent e) {
        String job = e.companyName() + " - " + e.jobRole();
        String message = switch (e.newStatus()) {
            case "APPLIED" -> "Your application to " + job + " was received.";
            case "IN_PROCESS" -> (e.roundNo() != null && e.roundNo() == 1
                    ? "Good news! You are shortlisted for " + job + ". "
                    : "You cleared the previous round of " + job + ". ")
                    + "Next: Round " + e.roundNo() + " - " + e.roundName()
                    + (e.roundDate() == null ? "" : " on " + DATE.format(e.roundDate())) + ".";
            case "SELECTED" -> "Congratulations! You are SELECTED at " + job + " (" + lpa(e.packageLpa())
                    + "). Accept or decline the offer in My applications.";
            case "REJECTED" -> "Your application to " + job + " was not selected"
                    + (e.roundName() == null ? "" : " after " + e.roundName()) + ".";
            case "WITHDRAWN" -> "You withdrew your application to " + job + ".";
            case "OFFER_ACCEPTED" -> "You accepted the offer from " + job + ". Congratulations!";
            case "OFFER_DECLINED" -> "You declined the offer from " + job + ".";
            default -> "Your application to " + job + " is now " + e.newStatus() + ".";
        };
        if (e.remarks() != null && !e.remarks().isBlank() && !"APPLIED".equals(e.newStatus())
                && !"WITHDRAWN".equals(e.newStatus())) {
            message += " Remarks: " + e.remarks().trim();
        }
        return message.length() > 500 ? message.substring(0, 497) + "..." : message;
    }

    private static boolean meets(Double minimum, Double value) {
        return minimum == null || (value != null && value >= minimum);
    }

    static String jobType(String jobType) {
        return switch (jobType == null ? "" : jobType) {
            case "INTERNSHIP" -> "internship";
            case "INTERNSHIP_PPO" -> "internship + PPO";
            default -> "full-time";
        };
    }

    static String lpa(Double value) {
        if (value == null) {
            return "package not given";
        }
        return (value == Math.rint(value) ? String.valueOf(value.intValue()) : String.valueOf(value)) + " LPA";
    }
}
