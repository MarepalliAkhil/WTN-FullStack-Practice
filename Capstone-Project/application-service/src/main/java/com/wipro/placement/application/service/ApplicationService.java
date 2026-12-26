package com.wipro.placement.application.service;

import com.wipro.placement.application.client.DriveDto;
import com.wipro.placement.application.client.ResumeDto;
import com.wipro.placement.application.client.StudentDto;
import com.wipro.placement.application.dto.ApplicationView;
import com.wipro.placement.application.dto.ApplyRequest;
import com.wipro.placement.application.dto.BulkActionRequest;
import com.wipro.placement.application.dto.BulkActionResult;
import com.wipro.placement.application.dto.DriveLookup;
import com.wipro.placement.application.dto.EligibilityCheck;
import com.wipro.placement.application.dto.EligibilityView;
import com.wipro.placement.application.dto.MyApplicationView;
import com.wipro.placement.application.entity.ApplicationAnswer;
import com.wipro.placement.application.entity.ApplicationHistory;
import com.wipro.placement.application.entity.ApplicationStatus;
import com.wipro.placement.application.entity.JobApplication;
import com.wipro.placement.application.entity.OfferStatus;
import com.wipro.placement.application.entity.PlacementRecord;
import com.wipro.placement.application.event.ApplicationStatusChangedEvent;
import com.wipro.placement.application.event.EventPublisher;
import com.wipro.placement.application.event.Topics;
import com.wipro.placement.application.exception.Errors;
import com.wipro.placement.application.repository.ApplicationHistoryRepository;
import com.wipro.placement.application.repository.ApplicationRepository;
import com.wipro.placement.application.repository.PlacementRecordRepository;
import com.wipro.placement.application.security.AuthUser;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

// Applying, the selection pipeline (one click = next round), offers and the history of every move
@Service
public class ApplicationService {

    private final ApplicationRepository repository;
    private final ApplicationHistoryRepository historyRepository;
    private final PlacementRecordRepository recordRepository;
    private final RemoteLookup remote;
    private final EligibilityChecker eligibilityChecker;
    private final DriveDetailsService driveDetailsService;
    private final EventPublisher publisher;
    private final Clock clock;

    public ApplicationService(ApplicationRepository repository, ApplicationHistoryRepository historyRepository,
                              PlacementRecordRepository recordRepository, RemoteLookup remote,
                              EligibilityChecker eligibilityChecker, DriveDetailsService driveDetailsService,
                              EventPublisher publisher, Clock clock) {
        this.repository = repository;
        this.historyRepository = historyRepository;
        this.recordRepository = recordRepository;
        this.remote = remote;
        this.eligibilityChecker = eligibilityChecker;
        this.driveDetailsService = driveDetailsService;
        this.publisher = publisher;
        this.clock = clock;
    }

    // ------------------------------------------------------------------ student

    // The eligibility checklist of one drive for the logged-in student
    @Transactional(readOnly = true)
    public EligibilityView eligibility(AuthUser user, int driveId) {
        StudentDto student = remote.student(user.getStudentId());
        DriveDto drive = remote.drive(driveId);
        List<EligibilityCheck> checks = eligibilityChecker.checks(student, drive, today(), placement(student));
        JobApplication existing = repository.findByStudentIdOrderByAppliedAtDesc(user.getStudentId()).stream()
                .filter(a -> a.getDriveId() == driveId).findFirst().orElse(null);
        return new EligibilityView(driveId, checks.stream().allMatch(EligibilityCheck::met), checks,
                existing == null ? null : existing.getApplicationId(), existing == null ? null : existing.stage());
    }

    // A student applies: profile and drive are read from the other services, every rule is checked,
    // the resume and the answers are checked, and a snapshot of the profile is stored
    @Transactional
    public ApplicationView apply(AuthUser user, ApplyRequest request) {
        int studentId = user.getStudentId();
        int driveId = request.driveId();
        if (repository.existsByStudentIdAndDriveId(studentId, driveId)) {
            throw Errors.conflict("You have already applied to this drive");
        }
        StudentDto student = remote.student(studentId);
        DriveDto drive = remote.drive(driveId);
        List<String> reasons = eligibilityChecker.reasons(
                eligibilityChecker.checks(student, drive, today(), placement(student)));
        if (!reasons.isEmpty()) {
            throw Errors.badRequest("You are not eligible for this drive: " + String.join("; ", reasons));
        }

        ResumeDto resume = null;
        if (request.resumeId() != null) {
            resume = remote.myResume(request.resumeId());
        } else if (drive.needsResume()) {
            throw Errors.badRequest("This drive needs a resume: choose one of your resumes or upload a new one");
        }

        JobApplication a = new JobApplication();
        a.setStudentId(studentId);
        a.setDriveId(driveId);
        a.setStudentName(student.fullName());
        a.setRollNumber(student.rollNumber());
        a.setEmail(student.email());
        a.setPhone(student.phone());
        a.setBranch(student.branch());
        a.setGraduationYear(student.graduationYear());
        a.setCgpa(student.cgpa());
        a.setBacklogs(student.backlogs());
        a.setTenthPercent(student.tenthPercent());
        a.setTwelfthPercent(student.twelfthPercent());
        a.setSkills(student.skills());
        if (resume != null) {
            a.setResumeId(resume.resumeId());
            a.setResumeTitle(resume.title());
        }
        a.setCompanyName(drive.companyName());
        a.setJobRole(drive.jobRole());
        a.setJobType(drive.jobType());
        a.setPackageLpa(drive.packageLpa());
        a.setStatus(ApplicationStatus.APPLIED);
        a.setCurrentRound(0);
        a.setAppliedAt(now());
        a.setUpdatedAt(a.getAppliedAt());
        answers(drive, request.answers()).forEach(a::addAnswer);
        JobApplication saved = repository.save(a);

        // normally created from the Kafka event "student-registered"; created here too if that event was missed
        if (recordRepository.findByStudentId(studentId).isEmpty()) {
            recordRepository.save(new PlacementRecord(studentId, student.fullName(), student.rollNumber(),
                    student.branch(), student.graduationYear(), now()));
        }
        history(saved, null, user, null);
        publish(saved, null, drive, user);
        return ApplicationView.of(saved);
    }

    @Transactional
    public ApplicationView withdraw(AuthUser user, int applicationId) {
        JobApplication a = get(applicationId);
        requireOwner(user, a);
        if (a.getStatus() != ApplicationStatus.APPLIED) {
            throw Errors.badRequest("You can withdraw only before you are shortlisted (this application is "
                    + a.stage() + ")");
        }
        String from = a.stage();
        ApplicationStatus old = a.getStatus();
        a.setStatus(ApplicationStatus.WITHDRAWN);
        a.setUpdatedAt(now());
        history(a, from, user, null);
        publish(repository.save(a), old, null, user);
        return ApplicationView.of(a);
    }

    // The student accepts or declines an offer. Accepting a full-time (or internship + PPO) offer marks
    // the student as placed, with this company and package.
    @Transactional
    public ApplicationView respondToOffer(AuthUser user, int applicationId, boolean accept) {
        JobApplication a = get(applicationId);
        requireOwner(user, a);
        if (a.getStatus() != ApplicationStatus.SELECTED || a.getOfferStatus() != OfferStatus.PENDING) {
            throw Errors.badRequest("There is no open offer on this application (" + a.stage() + ")");
        }
        String from = a.stage();
        a.setOfferStatus(accept ? OfferStatus.ACCEPTED : OfferStatus.DECLINED);
        a.setOfferRespondedAt(now());
        a.setUpdatedAt(now());
        if (accept && !"INTERNSHIP".equals(a.getJobType())) {
            PlacementRecord r = recordRepository.findByStudentId(a.getStudentId()).orElseGet(() ->
                    new PlacementRecord(a.getStudentId(), a.getStudentName(), a.getRollNumber(), a.getBranch(),
                            a.getGraduationYear(), a.getAppliedAt()));
            // a better ("dream") offer replaces the earlier one
            if (!r.isPlaced() || r.getPackageLpa() == null || a.getPackageLpa() > r.getPackageLpa()) {
                r.setPlaced(true);
                r.setCompanyName(a.getCompanyName());
                r.setPackageLpa(a.getPackageLpa());
                r.setPlacedAt(now());
                recordRepository.save(r);
            }
        }
        history(a, from, user, null);
        JobApplication saved = repository.save(a);
        publisher.publish(Topics.APPLICATION_STATUS_CHANGED, a.getStudentId(), event(saved, "SELECTED",
                accept ? "OFFER_ACCEPTED" : "OFFER_DECLINED", null, null, user));
        return ApplicationView.of(saved);
    }

    // My applications with history and the drive's rounds (live, behind a circuit breaker)
    @Transactional(readOnly = true)
    public List<MyApplicationView> mine(AuthUser user) {
        List<JobApplication> apps = repository.findByStudentIdOrderByAppliedAtDesc(user.getStudentId());
        Map<Integer, List<ApplicationHistory>> history = historyRepository
                .findByApplicationIdInOrderByChangedAtAscHistoryIdAsc(
                        apps.stream().map(JobApplication::getApplicationId).toList())
                .stream().collect(Collectors.groupingBy(ApplicationHistory::getApplicationId));
        Map<Integer, DriveLookup> drives = new HashMap<>();
        return apps.stream()
                .map(a -> MyApplicationView.of(ApplicationView.of(a),
                        history.getOrDefault(a.getApplicationId(), List.of()),
                        drives.computeIfAbsent(a.getDriveId(), driveDetailsService::details)))
                .toList();
    }

    // ------------------------------------------------------------------ faculty / recruiter and admin

    // ONE CLICK: applied -> round 1 -> round 2 -> ... -> selected (offer)
    @Transactional
    public ApplicationView advance(AuthUser staff, int applicationId, String remarks) {
        JobApplication a = get(applicationId);
        return ApplicationView.of(advance(staff, a, remote.drive(a.getDriveId()), remarks));
    }

    @Transactional
    public ApplicationView reject(AuthUser staff, int applicationId, String remarks) {
        return ApplicationView.of(reject(staff, get(applicationId), remarks));
    }

    // The same action for many candidates. Each one is checked on its own: the ones that cannot move
    // are reported with the reason, the others are moved.
    @Transactional
    public BulkActionResult bulk(AuthUser staff, BulkActionRequest request) {
        List<Integer> done = new ArrayList<>();
        List<BulkActionResult.Failure> failed = new ArrayList<>();
        Map<Integer, DriveDto> drives = new HashMap<>();
        for (Integer id : new HashSet<>(request.applicationIds()).stream().sorted().toList()) {
            try {
                JobApplication a = get(id);
                if (request.action() == BulkActionRequest.Action.ADVANCE) {
                    advance(staff, a, drives.computeIfAbsent(a.getDriveId(), remote::drive), request.remarks());
                } else {
                    reject(staff, a, request.remarks());
                }
                done.add(id);
            } catch (ResponseStatusException e) {
                if (e.getStatusCode().value() == 503) {
                    throw e; // a service is down: stop, nothing is half done for that application
                }
                failed.add(new BulkActionResult.Failure(id, e.getReason()));
            }
        }
        return new BulkActionResult(done, failed);
    }

    private JobApplication advance(AuthUser staff, JobApplication a, DriveDto drive, String remarks) {
        if (a.getStatus() != ApplicationStatus.APPLIED && a.getStatus() != ApplicationStatus.IN_PROCESS) {
            throw Errors.badRequest("Application " + a.getApplicationId() + " cannot move: it is " + a.stage());
        }
        List<DriveDto.Round> rounds = drive.roundList();
        String from = a.stage();
        ApplicationStatus old = a.getStatus();
        DriveDto.Round next = null;
        if (a.getCurrentRound() < rounds.size()) {
            next = rounds.get(a.getCurrentRound());
            a.setStatus(ApplicationStatus.IN_PROCESS);
            a.setCurrentRound(a.getCurrentRound() + 1);
            a.setCurrentRoundName(next.name());
        } else {
            a.setStatus(ApplicationStatus.SELECTED);
            a.setOfferStatus(OfferStatus.PENDING);
        }
        a.setRemarks(blankToNull(remarks));
        a.setUpdatedAt(now());
        history(a, from, staff, remarks);
        JobApplication saved = repository.save(a);
        publisher.publish(Topics.APPLICATION_STATUS_CHANGED, a.getStudentId(), event(saved, old.name(),
                saved.getStatus().name(), next, rounds.size(), staff));
        return saved;
    }

    private JobApplication reject(AuthUser staff, JobApplication a, String remarks) {
        if (a.getStatus() != ApplicationStatus.APPLIED && a.getStatus() != ApplicationStatus.IN_PROCESS) {
            throw Errors.badRequest("Application " + a.getApplicationId() + " cannot be rejected: it is "
                    + a.stage());
        }
        String from = a.stage();
        ApplicationStatus old = a.getStatus();
        a.setStatus(ApplicationStatus.REJECTED);
        a.setRemarks(blankToNull(remarks));
        a.setUpdatedAt(now());
        history(a, from, staff, remarks);
        publish(repository.save(a), old, null, staff);
        return a;
    }

    @Transactional(readOnly = true)
    public ApplicationView view(AuthUser user, int applicationId) {
        JobApplication a = get(applicationId);
        if (!user.canSeeStudent(a.getStudentId())) {
            throw new AccessDeniedException("Students can only see their own applications");
        }
        return ApplicationView.of(a);
    }

    @Transactional(readOnly = true)
    public List<ApplicationHistory> history(AuthUser user, int applicationId) {
        JobApplication a = get(applicationId);
        if (!user.canSeeStudent(a.getStudentId())) {
            throw new AccessDeniedException("Students can only see their own applications");
        }
        return historyRepository.findByApplicationIdOrderByChangedAtAscHistoryIdAsc(applicationId);
    }

    @Transactional(readOnly = true)
    public List<ApplicationView> list(Integer driveId, ApplicationStatus status) {
        return find(driveId, status).stream().map(ApplicationView::of).toList();
    }

    List<JobApplication> find(Integer driveId, ApplicationStatus status) {
        if (driveId != null && status != null) {
            return repository.findByDriveIdAndStatusOrderByAppliedAtAsc(driveId, status);
        }
        if (driveId != null) {
            return repository.findByDriveIdOrderByAppliedAtAsc(driveId);
        }
        if (status != null) {
            return repository.findByStatusOrderByAppliedAtDesc(status);
        }
        return repository.findAllByOrderByAppliedAtDesc();
    }

    public JobApplication get(int applicationId) {
        return repository.findById(applicationId)
                .orElseThrow(() -> Errors.notFound("Application not found with id " + applicationId));
    }

    // ------------------------------------------------------------------ helpers

    // Checks the answers against the drive's questions: required ones answered, YES_NO is Yes or No,
    // CHOICE is one of the options, no answers to unknown questions
    static List<ApplicationAnswer> answers(DriveDto drive, List<ApplyRequest.AnswerRequest> given) {
        Map<Integer, String> byQuestion = new HashMap<>();
        if (given != null) {
            for (ApplyRequest.AnswerRequest x : given) {
                byQuestion.put(x.questionId(), x.answer() == null ? "" : x.answer().trim());
            }
        }
        Map<Integer, DriveDto.Question> questions = drive.questionList().stream()
                .collect(Collectors.toMap(DriveDto.Question::questionId, Function.identity()));
        Set<Integer> unknown = new HashSet<>(byQuestion.keySet());
        unknown.removeAll(questions.keySet());
        if (!unknown.isEmpty()) {
            throw Errors.badRequest("Unknown question id(s) for this drive: " + unknown);
        }
        List<ApplicationAnswer> answers = new ArrayList<>();
        for (DriveDto.Question q : drive.questionList()) {
            String answer = byQuestion.getOrDefault(q.questionId(), "");
            if (answer.isEmpty()) {
                if (q.required()) {
                    throw Errors.badRequest("Please answer: " + q.text());
                }
                continue;
            }
            if ("YES_NO".equals(q.type()) && !answer.equals("Yes") && !answer.equals("No")) {
                throw Errors.badRequest("Answer Yes or No to: " + q.text());
            }
            if ("CHOICE".equals(q.type()) && (q.options() == null || !q.options().contains(answer))) {
                throw Errors.badRequest("Choose one of the options for: " + q.text());
            }
            answers.add(new ApplicationAnswer(q.questionId(), q.questionNo(), q.text(), answer));
        }
        return answers;
    }

    private PlacementRecord placement(StudentDto student) {
        return recordRepository.findByStudentId(student.studentId()).orElse(null);
    }

    private void requireOwner(AuthUser user, JobApplication a) {
        if (!Objects.equals(a.getStudentId(), user.getStudentId())) {
            throw new AccessDeniedException("This is not your application");
        }
    }

    private void history(JobApplication a, String from, AuthUser by, String remarks) {
        if (a.getApplicationId() == null) {
            a = repository.save(a);
        }
        historyRepository.save(new ApplicationHistory(a.getApplicationId(), from, a.stage(), blankToNull(remarks),
                by.getEmail(), now()));
    }

    private void publish(JobApplication a, ApplicationStatus old, DriveDto drive, AuthUser by) {
        publisher.publish(Topics.APPLICATION_STATUS_CHANGED, a.getStudentId(), event(a,
                old == null ? null : old.name(), a.getStatus().name(), null,
                drive == null ? null : drive.roundList().size(), by));
    }

    private ApplicationStatusChangedEvent event(JobApplication a, String oldStatus, String newStatus,
                                                DriveDto.Round round, Integer totalRounds, AuthUser by) {
        return new ApplicationStatusChangedEvent(a.getApplicationId(), a.getStudentId(), a.getDriveId(),
                a.getCompanyName(), a.getJobRole(), oldStatus, newStatus,
                round == null ? (a.getCurrentRound() == 0 ? null : a.getCurrentRound()) : round.roundNo(),
                round == null ? a.getCurrentRoundName() : round.name(), totalRounds,
                round == null ? null : round.roundDate(), round == null ? null : round.venue(),
                a.getPackageLpa(), a.getResumeTitle(), a.getRemarks(), by.getEmail(), now());
    }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }

    private LocalDate today() {
        return LocalDate.now(clock);
    }

    private LocalDateTime now() {
        return LocalDateTime.now(clock);
    }
}
