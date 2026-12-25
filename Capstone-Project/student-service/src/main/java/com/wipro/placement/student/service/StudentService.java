package com.wipro.placement.student.service;

import com.wipro.placement.student.dto.ProfileData;
import com.wipro.placement.student.dto.ProfileRequest;
import com.wipro.placement.student.dto.StudentStats;
import com.wipro.placement.student.dto.VerificationRequest;
import com.wipro.placement.student.entity.Branch;
import com.wipro.placement.student.entity.NotificationType;
import com.wipro.placement.student.entity.Student;
import com.wipro.placement.student.entity.VerificationStatus;
import com.wipro.placement.student.event.EventPublisher;
import com.wipro.placement.student.event.StudentDeletedEvent;
import com.wipro.placement.student.event.StudentRegisteredEvent;
import com.wipro.placement.student.event.StudentUpdatedEvent;
import com.wipro.placement.student.event.Topics;
import com.wipro.placement.student.exception.Errors;
import com.wipro.placement.student.mail.MailService;
import com.wipro.placement.student.mail.MailTemplates;
import com.wipro.placement.student.repository.AppUserRepository;
import com.wipro.placement.student.repository.NotificationRepository;
import com.wipro.placement.student.repository.ResumeRepository;
import com.wipro.placement.student.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Service
public class StudentService {

    static final String REVERIFY = "Verified details changed: verification needed again";

    private final StudentRepository repository;
    private final AppUserRepository userRepository;
    private final NotificationRepository notificationRepository;
    private final ResumeRepository resumeRepository;
    private final NotificationService notificationService;
    private final EventPublisher publisher;
    private final MailService mailService;

    public StudentService(StudentRepository repository, AppUserRepository userRepository,
                          NotificationRepository notificationRepository, ResumeRepository resumeRepository,
                          NotificationService notificationService, EventPublisher publisher,
                          MailService mailService) {
        this.repository = repository;
        this.userRepository = userRepository;
        this.notificationRepository = notificationRepository;
        this.resumeRepository = resumeRepository;
        this.notificationService = notificationService;
        this.publisher = publisher;
        this.mailService = mailService;
    }

    public List<Student> search(Branch branch, VerificationStatus status) {
        return repository.search(branch, status);
    }

    public Student getById(int id) {
        return repository.findById(id).orElseThrow(() -> Errors.notFound("Student not found with id " + id));
    }

    public StudentStats stats() {
        return new StudentStats(repository.count(), repository.countByVerificationStatus(VerificationStatus.PENDING),
                repository.countByVerificationStatus(VerificationStatus.VERIFIED),
                repository.countByVerificationStatus(VerificationStatus.REJECTED));
    }

    // Called by AuthService.register inside its transaction
    Student register(Student s) {
        s.setVerificationStatus(VerificationStatus.PENDING);
        Student saved = repository.save(s);
        publisher.publish(Topics.STUDENT_REGISTERED, saved.getStudentId(), new StudentRegisteredEvent(
                saved.getStudentId(), saved.getFullName(), saved.getRollNumber(), saved.getBranch().name(),
                saved.getGraduationYear(), LocalDateTime.now()));
        notificationService.create(saved.getStudentId(), NotificationType.PROFILE_VERIFICATION,
                "Welcome! Upload your resume. The placement cell will verify your profile before you can apply.");
        mailService.send(saved.getEmail(), MailTemplates.welcome(saved.getFullName(), mailService.portalUrl()));
        return saved;
    }

    // A student's own update. After verification the verified details are locked: changing them
    // sends the profile back to PENDING, so the placement cell checks them again.
    @Transactional
    public Student updateProfile(int studentId, ProfileRequest r) {
        Student s = getById(studentId);
        boolean verifiedDetailsChanged = !Objects.equals(s.getFullName(), r.fullName().trim())
                || s.getBranch() != r.branch()
                || !Objects.equals(s.getGraduationYear(), r.graduationYear())
                || !Objects.equals(s.getCgpa(), r.cgpa())
                || !Objects.equals(s.getBacklogs(), r.backlogs())
                || !Objects.equals(s.getTenthPercent(), r.tenthPercent())
                || !Objects.equals(s.getTwelfthPercent(), r.twelfthPercent());
        copyProfile(s, r);
        if (verifiedDetailsChanged && s.getVerificationStatus() != VerificationStatus.PENDING) {
            s.setVerificationStatus(VerificationStatus.PENDING);
            s.setVerificationRemarks(REVERIFY);
        }
        Student saved = repository.save(s);
        publisher.publish(Topics.STUDENT_UPDATED, saved.getStudentId(), new StudentUpdatedEvent(saved.getStudentId(),
                saved.getFullName(), saved.getRollNumber(), saved.getBranch().name(), saved.getGraduationYear(),
                LocalDateTime.now()));
        return saved;
    }

    // Faculty / recruiter or admin verifies or rejects a profile; the student gets a notification and an e-mail
    @Transactional
    public Student verify(int id, VerificationRequest r) {
        Student s = getById(id);
        if (r.status() == VerificationStatus.REJECTED && (r.remarks() == null || r.remarks().isBlank())) {
            throw Errors.badRequest("Give remarks when rejecting a profile, so the student knows what to correct");
        }
        s.setVerificationStatus(r.status());
        s.setVerificationRemarks(r.remarks() == null || r.remarks().isBlank() ? null : r.remarks().trim());
        Student saved = repository.save(s);
        boolean verified = r.status() == VerificationStatus.VERIFIED;
        if (r.status() != VerificationStatus.PENDING) {
            String message = verified
                    ? "Your placement profile has been VERIFIED. You can now apply to eligible drives."
                    : "Your placement profile was REJECTED. Remarks: " + saved.getVerificationRemarks()
                      + ". Please correct your profile.";
            notificationService.create(id, NotificationType.PROFILE_VERIFICATION, message);
            mailService.send(saved.getEmail(), MailTemplates.verification(saved.getFullName(), verified,
                    saved.getVerificationRemarks(), mailService.portalUrl()));
        }
        return saved;
    }

    // Deletes the student, the login, the resumes and the notifications; Application Service is told through Kafka
    @Transactional
    public void delete(int id) {
        getById(id);
        userRepository.deleteByStudentId(id);
        notificationRepository.deleteByStudentId(id);
        resumeRepository.deleteByStudentId(id);
        repository.deleteById(id);
        publisher.publish(Topics.STUDENT_DELETED, id, new StudentDeletedEvent(id, LocalDateTime.now()));
    }

    static void copyProfile(Student s, ProfileData p) {
        s.setFullName(p.fullName().trim());
        s.setPhone(p.phone().trim());
        s.setBranch(p.branch());
        s.setGraduationYear(p.graduationYear());
        s.setCgpa(p.cgpa());
        s.setBacklogs(p.backlogs());
        s.setTenthPercent(p.tenthPercent());
        s.setTwelfthPercent(p.twelfthPercent());
        s.setSkills(blankToNull(p.skills()));
        s.setResumeLink(blankToNull(p.resumeLink()));
        s.setLinkedinUrl(blankToNull(p.linkedinUrl()));
        s.setGithubUrl(blankToNull(p.githubUrl()));
    }

    static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
