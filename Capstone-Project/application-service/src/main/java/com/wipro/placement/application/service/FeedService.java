package com.wipro.placement.application.service;

import com.wipro.placement.application.client.DriveDto;
import com.wipro.placement.application.client.StudentDto;
import com.wipro.placement.application.dto.EligibilityCheck;
import com.wipro.placement.application.dto.FeedResponse;
import com.wipro.placement.application.entity.JobApplication;
import com.wipro.placement.application.entity.PlacementRecord;
import com.wipro.placement.application.repository.ApplicationRepository;
import com.wipro.placement.application.repository.PlacementRecordRepository;
import com.wipro.placement.application.security.AuthUser;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

// The student's job feed: every OPEN drive, tagged Eligible / Not eligible (with the checklist)
// and Applied. Company Service is called behind a circuit breaker: if it is down, the feed says so.
@Service
public class FeedService {

    static final String UNAVAILABLE = "Job posts are temporarily unavailable. Please try again in a few minutes.";

    private final DriveDetailsService driveDetailsService;
    private final RemoteLookup remote;
    private final EligibilityChecker checker;
    private final ApplicationRepository applicationRepository;
    private final PlacementRecordRepository recordRepository;
    private final Clock clock;

    public FeedService(DriveDetailsService driveDetailsService, RemoteLookup remote, EligibilityChecker checker,
                       ApplicationRepository applicationRepository, PlacementRecordRepository recordRepository,
                       Clock clock) {
        this.driveDetailsService = driveDetailsService;
        this.remote = remote;
        this.checker = checker;
        this.applicationRepository = applicationRepository;
        this.recordRepository = recordRepository;
        this.clock = clock;
    }

    public FeedResponse feed(AuthUser user) {
        Optional<List<DriveDto>> drives = driveDetailsService.openDrives();
        if (drives.isEmpty()) {
            return new FeedResponse(false, UNAVAILABLE, List.of());
        }
        StudentDto student = remote.student(user.getStudentId());
        PlacementRecord record = recordRepository.findByStudentId(user.getStudentId()).orElse(null);
        Map<Integer, JobApplication> applied = applicationRepository
                .findByStudentIdOrderByAppliedAtDesc(user.getStudentId()).stream()
                .collect(Collectors.toMap(JobApplication::getDriveId, Function.identity(), (a, b) -> a));
        LocalDate today = LocalDate.now(clock);
        List<FeedResponse.Item> items = drives.get().stream()
                .map(d -> {
                    List<EligibilityCheck> checks = checker.checks(student, d, today, record);
                    JobApplication a = applied.get(d.driveId());
                    return new FeedResponse.Item(d, checks.stream().allMatch(EligibilityCheck::met), checks,
                            a == null ? null : a.getApplicationId(), a == null ? null : a.stage());
                })
                // eligible first, then the nearest deadline
                .sorted(Comparator.comparing((FeedResponse.Item i) -> !i.eligible())
                        .thenComparing(i -> i.drive().lastDateToApply()))
                .toList();
        String message = "VERIFIED".equals(student.verificationStatus()) ? null
                : "Your profile must be VERIFIED by the placement cell before you can apply.";
        return new FeedResponse(true, message, items);
    }
}
