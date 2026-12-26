package com.wipro.placement.application.service;

import com.wipro.placement.application.client.DriveDto;
import com.wipro.placement.application.client.StudentDto;
import com.wipro.placement.application.dto.EligibilityCheck;
import com.wipro.placement.application.entity.PlacementRecord;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

// The placement rules as a checklist: every rule of the drive, what it needs, what the student has,
// and whether it is met. The student may apply only when every line is met.
@Component
public class EligibilityChecker {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH);

    public List<EligibilityCheck> checks(StudentDto s, DriveDto d, LocalDate today, PlacementRecord record) {
        List<EligibilityCheck> checks = new ArrayList<>();

        boolean verified = "VERIFIED".equals(s.verificationStatus());
        checks.add(new EligibilityCheck("Profile verified", "VERIFIED", s.verificationStatus(), verified,
                "your profile is not verified yet (status " + s.verificationStatus() + ")"));

        boolean open = "OPEN".equals(d.status()) && !today.isAfter(d.lastDateToApply());
        String deadline = DATE.format(d.lastDateToApply());
        checks.add(new EligibilityCheck("Applications open", "open until " + deadline,
                "OPEN".equals(d.status()) ? (open ? "open" : "last date passed") : d.status().toLowerCase(Locale.ROOT),
                open, "OPEN".equals(d.status()) ? "the last date to apply (" + deadline + ") has passed"
                        : "the drive is not open (status " + d.status() + ")"));

        List<String> branches = d.branches() == null ? List.of() : d.branches();
        checks.add(new EligibilityCheck("Branch", String.join(", ", branches), s.branch(),
                branches.contains(s.branch()),
                "branch " + s.branch() + " is not allowed (allowed: " + String.join(", ", branches) + ")"));

        checks.add(new EligibilityCheck("Passing year", String.valueOf(d.graduationYear()),
                String.valueOf(s.graduationYear()), d.graduationYear().equals(s.graduationYear()),
                "the drive is for the " + d.graduationYear() + " batch, not " + s.graduationYear()));

        checks.add(new EligibilityCheck("CGPA", num(d.minCgpa()) + " or more", num(s.cgpa()),
                s.cgpa() >= d.minCgpa(), "CGPA " + num(s.cgpa()) + " is below the minimum " + num(d.minCgpa())));

        checks.add(new EligibilityCheck("Active backlogs", "at most " + d.maxBacklogs(), String.valueOf(s.backlogs()),
                s.backlogs() <= d.maxBacklogs(),
                s.backlogs() + " backlogs is more than the maximum " + d.maxBacklogs()));

        if (d.minTenthPercent() != null) {
            checks.add(percentCheck("10th %", d.minTenthPercent(), s.tenthPercent()));
        }
        if (d.minTwelfthPercent() != null) {
            checks.add(percentCheck("12th / diploma %", d.minTwelfthPercent(), s.twelfthPercent()));
        }

        // placement policy ("dream offer"): after accepting a placement offer, a student may apply only to
        // drives that allow placed students AND pay more than the offer already accepted
        if (record != null && record.isPlaced()) {
            Double current = record.getPackageLpa() == null ? 0.0 : record.getPackageLpa();
            boolean allowed = d.allowPlacedStudents() && d.packageLpa() > current;
            String yours = "placed at " + record.getCompanyName() + " (" + num(current) + " LPA)";
            String reason = !d.allowPlacedStudents()
                    ? "you are already placed at " + record.getCompanyName() + " and this drive is only for students "
                      + "who are not placed"
                    : "placement policy: the package must be higher than your current offer (" + num(current) + " LPA)";
            checks.add(new EligibilityCheck("Placement policy",
                    d.allowPlacedStudents() ? "package above your offer" : "not placed yet", yours, allowed, reason));
        }
        return checks;
    }

    // the reasons of the lines that are not met (empty list = eligible)
    public List<String> reasons(List<EligibilityCheck> checks) {
        return checks.stream().filter(c -> !c.met()).map(EligibilityCheck::reason).toList();
    }

    private static EligibilityCheck percentCheck(String name, Double minimum, Double value) {
        boolean met = value != null && value >= minimum;
        return new EligibilityCheck(name, num(minimum) + " or more", value == null ? "not given" : num(value), met,
                name + " " + (value == null ? "is not in your profile" : num(value) + " is below the minimum "
                        + num(minimum)));
    }

    static String num(Double value) {
        if (value == null) {
            return "-";
        }
        return value == Math.rint(value) ? String.valueOf(value.intValue()) : String.valueOf(value);
    }
}
