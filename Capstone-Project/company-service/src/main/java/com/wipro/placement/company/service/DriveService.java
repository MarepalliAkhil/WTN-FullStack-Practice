package com.wipro.placement.company.service;

import com.wipro.placement.company.dto.DriveRequest;
import com.wipro.placement.company.dto.DriveResponse;
import com.wipro.placement.company.entity.Branch;
import com.wipro.placement.company.entity.Drive;
import com.wipro.placement.company.entity.DriveQuestion;
import com.wipro.placement.company.entity.DriveRound;
import com.wipro.placement.company.entity.DriveStatus;
import com.wipro.placement.company.entity.QuestionType;
import com.wipro.placement.company.event.DrivePublishedEvent;
import com.wipro.placement.company.event.EventPublisher;
import com.wipro.placement.company.event.Topics;
import com.wipro.placement.company.exception.Errors;
import com.wipro.placement.company.repository.DriveRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.IntStream;

@Service
public class DriveService {

    // Allowed status changes. COMPLETED is final.
    static final Map<DriveStatus, Set<DriveStatus>> TRANSITIONS = Map.of(
            DriveStatus.DRAFT, Set.of(DriveStatus.OPEN),
            DriveStatus.OPEN, Set.of(DriveStatus.CLOSED),
            DriveStatus.CLOSED, Set.of(DriveStatus.OPEN, DriveStatus.COMPLETED),
            DriveStatus.COMPLETED, Set.of());

    private final DriveRepository repository;
    private final CompanyService companyService;
    private final EventPublisher publisher;
    private final Clock clock;

    public DriveService(DriveRepository repository, CompanyService companyService, EventPublisher publisher, Clock clock) {
        this.repository = repository;
        this.companyService = companyService;
        this.publisher = publisher;
        this.clock = clock;
    }

    // All drives, filtered by any of: status, company, job type, work mode, minimum package,
    // location (part of the name) and a search text that matches the role, company or skills
    @Transactional(readOnly = true)
    public List<DriveResponse> search(DriveFilter f) {
        List<Drive> drives;
        if (f.companyId() != null) {
            drives = repository.findByCompanyCompanyIdOrderByLastDateToApplyDesc(f.companyId());
        } else if (f.status() != null) {
            drives = repository.findByStatusOrderByLastDateToApplyAsc(f.status());
        } else {
            drives = repository.findAllByOrderByLastDateToApplyDesc();
        }
        return drives.stream().filter(f::matches).map(DriveResponse::of).toList();
    }

    @Transactional(readOnly = true)
    public DriveResponse getById(int id) {
        return DriveResponse.of(find(id));
    }

    @Transactional(readOnly = true)
    public List<DriveResponse> eligible(Branch branch, double cgpa, int backlogs, int graduationYear,
                                        Double tenthPercent, Double twelfthPercent) {
        return repository.findEligible(branch, cgpa, backlogs, graduationYear, today()).stream()
                .filter(d -> meets(d.getMinTenthPercent(), tenthPercent))
                .filter(d -> meets(d.getMinTwelfthPercent(), twelfthPercent))
                .map(DriveResponse::of).toList();
    }

    // Closes every OPEN drive whose last date to apply has passed. Called every minute by DriveAutoCloser.
    @Transactional
    public int closeExpiredDrives() {
        List<Drive> expired = repository.findByStatusAndLastDateToApplyBefore(DriveStatus.OPEN, today());
        expired.forEach(d -> d.setStatus(DriveStatus.CLOSED));
        repository.saveAll(expired);
        return expired.size();
    }

    private static boolean meets(Double minimum, Double value) {
        return minimum == null || (value != null && value >= minimum);
    }

    @Transactional
    public DriveResponse create(DriveRequest r) {
        DriveStatus status = r.status() == null ? DriveStatus.DRAFT : r.status();
        if (status != DriveStatus.DRAFT && status != DriveStatus.OPEN) {
            throw Errors.badRequest("A new drive can only be DRAFT or OPEN");
        }
        Drive d = new Drive();
        apply(d, r);
        d.setStatus(status);
        if (status == DriveStatus.OPEN) {
            requireFutureLastDate(d);
        }
        Drive saved = repository.save(d);
        if (status == DriveStatus.OPEN) {
            publish(saved);
        }
        return DriveResponse.of(saved);
    }

    @Transactional
    public DriveResponse update(int id, DriveRequest r) {
        Drive d = find(id);
        if (d.getStatus() == DriveStatus.COMPLETED) {
            throw Errors.badRequest("A COMPLETED drive cannot be changed");
        }
        apply(d, r);
        if (d.getStatus() == DriveStatus.OPEN) {
            requireFutureLastDate(d);
        }
        return DriveResponse.of(repository.save(d));
    }

    // Open, close or complete a drive. Opening sends "drive-published" (eligible students are notified).
    @Transactional
    public DriveResponse changeStatus(int id, DriveStatus newStatus) {
        Drive d = find(id);
        if (!TRANSITIONS.get(d.getStatus()).contains(newStatus)) {
            throw Errors.badRequest("Status cannot change from " + d.getStatus() + " to " + newStatus);
        }
        if (newStatus == DriveStatus.OPEN) {
            requireFutureLastDate(d);
        }
        d.setStatus(newStatus);
        Drive saved = repository.save(d);
        if (newStatus == DriveStatus.OPEN) {
            publish(saved);
        }
        return DriveResponse.of(saved);
    }

    @Transactional
    public void delete(int id) {
        Drive d = find(id);
        if (d.getStatus() != DriveStatus.DRAFT) {
            throw Errors.conflict("Only DRAFT drives can be deleted; close or complete this drive instead");
        }
        repository.delete(d);
    }

    private Drive find(int id) {
        return repository.findById(id).orElseThrow(() -> Errors.notFound("Drive not found with id " + id));
    }

    private void apply(Drive d, DriveRequest r) {
        d.setCompany(companyService.forDrive(r.companyName(), r.companyId()));
        d.setJobRole(r.jobRole().trim());
        d.setJobType(r.jobType());
        d.setJobLocation(CompanyService.blankToNull(r.jobLocation()));
        d.setWorkMode(r.workMode());
        d.setOpenings(r.openings());
        d.setJoiningDate(r.joiningDate());
        d.setDescription(CompanyService.blankToNull(r.description()));
        d.setPackageLpa(r.packageLpa());
        d.setBaseSalaryLpa(r.baseSalaryLpa());
        d.setStipendPerMonth(r.stipendPerMonth());
        d.setJoiningBonus(r.joiningBonus());
        d.setBondMonths(r.bondMonths());
        d.setMinCgpa(r.minCgpa());
        d.setMaxBacklogs(r.maxBacklogs());
        d.setGraduationYear(r.graduationYear());
        d.setMinTenthPercent(r.minTenthPercent());
        d.setMinTwelfthPercent(r.minTwelfthPercent());
        d.setRequiredSkills(CompanyService.blankToNull(r.requiredSkills()));
        d.setAllowPlacedStudents(r.allowPlacedStudents());
        d.setBranches(new HashSet<>(r.branches()));
        Set<String> benefits = new LinkedHashSet<>();
        if (r.benefits() != null) {
            r.benefits().forEach(b -> benefits.add(b.trim()));
        }
        d.getBenefits().clear();
        d.getBenefits().addAll(benefits);
        d.replaceRounds(IntStream.range(0, r.rounds().size())
                .mapToObj(i -> {
                    var x = r.rounds().get(i);
                    return new DriveRound(i + 1, x.name().trim(), x.mode(), x.roundDate(),
                            CompanyService.blankToNull(x.venue()));
                }).toList());
        List<com.wipro.placement.company.dto.QuestionRequest> qs = r.questions() == null ? List.of() : r.questions();
        d.replaceQuestions(IntStream.range(0, qs.size())
                .mapToObj(i -> {
                    var q = qs.get(i);
                    String options = q.type() == QuestionType.CHOICE
                            ? String.join("|", q.options().stream().filter(o -> o != null && !o.isBlank())
                                    .map(o -> o.trim().replace("|", "/")).toList())
                            : null;
                    return new DriveQuestion(i + 1, q.text().trim(), q.type(), options, q.required());
                }).toList());
        d.setResumeRequired(r.resumeRequired() == null || r.resumeRequired());
        d.setLastDateToApply(r.lastDateToApply());
        d.setDriveDate(r.driveDate());
    }

    private void requireFutureLastDate(Drive d) {
        if (d.getLastDateToApply().isBefore(today())) {
            throw Errors.badRequest("The last date to apply is in the past: change it before opening the drive");
        }
    }

    private void publish(Drive d) {
        publisher.publish(Topics.DRIVE_PUBLISHED, d.getDriveId(), new DrivePublishedEvent(d.getDriveId(),
                d.getCompany().getName(), d.getJobRole(), d.getJobType().name(), d.getPackageLpa(),
                d.getJobLocation(), d.getBranches().stream().map(Enum::name).sorted().toList(), d.getMinCgpa(),
                d.getMaxBacklogs(), d.getGraduationYear(), d.getMinTenthPercent(), d.getMinTwelfthPercent(),
                d.getLastDateToApply(), LocalDateTime.now(clock)));
    }

    private LocalDate today() {
        return LocalDate.now(clock);
    }
}
