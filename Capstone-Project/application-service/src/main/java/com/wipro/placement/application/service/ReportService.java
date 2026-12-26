package com.wipro.placement.application.service;

import com.wipro.placement.application.client.DriveDto;
import com.wipro.placement.application.dto.DriveStats;
import com.wipro.placement.application.dto.ReportSummary;
import com.wipro.placement.application.entity.OfferStatus;
import com.wipro.placement.application.dto.ReportSummary.BranchStats;
import com.wipro.placement.application.dto.ReportSummary.CompanyStats;
import com.wipro.placement.application.entity.ApplicationStatus;
import com.wipro.placement.application.entity.JobApplication;
import com.wipro.placement.application.entity.PlacementRecord;
import com.wipro.placement.application.repository.ApplicationRepository;
import com.wipro.placement.application.repository.PlacementRecordRepository;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.stream.Collectors;

@Service
public class ReportService {

    private final PlacementRecordRepository recordRepository;
    private final ApplicationRepository applicationRepository;

    private final RemoteLookup remote;

    public ReportService(PlacementRecordRepository recordRepository, ApplicationRepository applicationRepository,
                         RemoteLookup remote) {
        this.recordRepository = recordRepository;
        this.applicationRepository = applicationRepository;
        this.remote = remote;
    }

    public ReportSummary summary() {
        List<PlacementRecord> records = recordRepository.findAll();
        List<JobApplication> applications = applicationRepository.findAll();
        List<PlacementRecord> placed = records.stream().filter(PlacementRecord::isPlaced).toList();

        Double highest = placed.stream().map(PlacementRecord::getPackageLpa).filter(Objects::nonNull)
                .max(Double::compare).orElse(null);
        Double average = placed.stream().map(PlacementRecord::getPackageLpa).filter(Objects::nonNull)
                .mapToDouble(Double::doubleValue).average().stream().map(ReportService::round).boxed()
                .findFirst().orElse(null);

        Map<String, Long> byStatus = new LinkedHashMap<>();
        for (ApplicationStatus s : ApplicationStatus.values()) {
            byStatus.put(s.name(), applications.stream().filter(a -> a.getStatus() == s).count());
        }

        List<BranchStats> byBranch = records.stream()
                .collect(Collectors.groupingBy(r -> r.getBranch() == null ? "-" : r.getBranch(), TreeMap::new,
                        Collectors.toList()))
                .entrySet().stream()
                .map(e -> {
                    long total = e.getValue().size();
                    long p = e.getValue().stream().filter(PlacementRecord::isPlaced).count();
                    return new BranchStats(e.getKey(), total, p, percent(p, total));
                }).toList();

        List<CompanyStats> byCompany = applications.stream()
                .filter(a -> a.getStatus() == ApplicationStatus.SELECTED && a.getOfferStatus() != OfferStatus.DECLINED)
                .collect(Collectors.groupingBy(JobApplication::getCompanyName))
                .entrySet().stream()
                .map(e -> new CompanyStats(e.getKey(), e.getValue().size(), e.getValue().stream()
                        .map(JobApplication::getPackageLpa).filter(Objects::nonNull).max(Double::compare).orElse(null)))
                .sorted(Comparator.comparingLong(CompanyStats::offers).reversed().thenComparing(CompanyStats::companyName))
                .toList();

        return new ReportSummary(records.size(), placed.size(), percent(placed.size(), records.size()), highest, average,
                applications.size(), byStatus, byBranch, byCompany);
    }

    // Statistics of one drive: how many reached and cleared each round, offers and their answers
    public DriveStats driveStats(int driveId) {
        DriveDto drive = remote.drive(driveId);
        List<JobApplication> apps = applicationRepository.findByDriveIdOrderByAppliedAtAsc(driveId);
        List<DriveStats.RoundStats> rounds = drive.roundList().stream().map(r -> {
            int no = r.roundNo();
            long reached = apps.stream().filter(a -> a.getCurrentRound() >= no
                    || a.getStatus() == ApplicationStatus.SELECTED).count();
            long current = apps.stream().filter(a -> a.getStatus() == ApplicationStatus.IN_PROCESS
                    && a.getCurrentRound() == no).count();
            long cleared = apps.stream().filter(a -> a.getCurrentRound() > no
                    || a.getStatus() == ApplicationStatus.SELECTED).count();
            return new DriveStats.RoundStats(no, r.name(), reached, current, cleared);
        }).toList();
        return new DriveStats(driveId, drive.companyName(), drive.jobRole(), apps.size(),
                count(apps, ApplicationStatus.APPLIED), count(apps, ApplicationStatus.IN_PROCESS),
                count(apps, ApplicationStatus.SELECTED), offers(apps, OfferStatus.PENDING),
                offers(apps, OfferStatus.ACCEPTED), offers(apps, OfferStatus.DECLINED),
                count(apps, ApplicationStatus.REJECTED), count(apps, ApplicationStatus.WITHDRAWN), rounds);
    }

    private static long count(List<JobApplication> apps, ApplicationStatus status) {
        return apps.stream().filter(a -> a.getStatus() == status).count();
    }

    private static long offers(List<JobApplication> apps, OfferStatus offer) {
        return apps.stream().filter(a -> a.getStatus() == ApplicationStatus.SELECTED && a.getOfferStatus() == offer)
                .count();
    }

    static double percent(long part, long total) {
        return total == 0 ? 0 : round(100.0 * part / total);
    }

    static double round(double value) {
        return Math.round(value * 100) / 100.0;
    }
}
