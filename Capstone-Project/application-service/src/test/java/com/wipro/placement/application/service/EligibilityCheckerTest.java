package com.wipro.placement.application.service;

import com.wipro.placement.application.TestData;
import com.wipro.placement.application.client.DriveDto;
import com.wipro.placement.application.client.StudentDto;
import com.wipro.placement.application.dto.EligibilityCheck;
import com.wipro.placement.application.entity.PlacementRecord;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EligibilityCheckerTest {

    private static final LocalDate TODAY = LocalDate.of(2027, 1, 1);

    private final EligibilityChecker checker = new EligibilityChecker();

    private EligibilityCheck line(List<EligibilityCheck> checks, String criterion) {
        return checks.stream().filter(c -> c.criterion().equals(criterion)).findFirst().orElseThrow();
    }

    @Test
    void eligibleStudent_everyLineMet() {
        List<EligibilityCheck> checks = checker.checks(TestData.verified(), TestData.drive(), TODAY, null);

        assertTrue(checks.stream().allMatch(EligibilityCheck::met));
        assertEquals(List.of("Profile verified", "Applications open", "Branch", "Passing year", "CGPA",
                "Active backlogs", "10th %"), checks.stream().map(EligibilityCheck::criterion).toList());
        assertEquals("6.5 or more", line(checks, "CGPA").required());
        assertEquals("8.4", line(checks, "CGPA").yours());
        assertTrue(checker.reasons(checks).isEmpty());
    }

    @Test
    void everyBrokenRule_isListedWithItsReason() {
        StudentDto s = new StudentDto(5, "R1", "Ravi", "r@u.edu", null, "MECH", 2026, 6.0, 2, 55.0, null, null,
                "PENDING");
        List<String> reasons = checker.reasons(checker.checks(s, TestData.drive(), LocalDate.of(2027, 1, 16), null));

        assertEquals(List.of(
                "your profile is not verified yet (status PENDING)",
                "the last date to apply (15 Jan 2027) has passed",
                "branch MECH is not allowed (allowed: CSE, IT)",
                "the drive is for the 2027 batch, not 2026",
                "CGPA 6 is below the minimum 6.5",
                "2 backlogs is more than the maximum 0",
                "10th % 55 is below the minimum 60"), reasons);
    }

    @Test
    void closedDrive_notOpen() {
        DriveDto d = TestData.drive();
        DriveDto closed = new DriveDto(d.driveId(), d.companyId(), d.companyName(), d.jobRole(), d.jobType(),
                d.jobLocation(), d.workMode(), d.openings(), d.packageLpa(), d.stipendPerMonth(), d.bondMonths(),
                d.minCgpa(), d.maxBacklogs(), d.graduationYear(), d.minTenthPercent(), d.minTwelfthPercent(),
                d.requiredSkills(), d.allowPlacedStudents(), d.branches(), d.benefits(), d.rounds(), d.questions(),
                d.resumeRequired(), d.lastDateToApply(), d.driveDate(), "CLOSED");

        EligibilityCheck open = line(checker.checks(TestData.verified(), closed, TODAY, null), "Applications open");

        assertFalse(open.met());
        assertEquals("the drive is not open (status CLOSED)", open.reason());
    }

    @Test
    void placementPolicy_placedStudentNeedsAllowedDriveWithHigherPackage() {
        PlacementRecord placed = new PlacementRecord(5, "Ravi", "R1", "CSE", 2027, null);
        placed.setPlaced(true);
        placed.setCompanyName("TCS");
        placed.setPackageLpa(7.0);

        EligibilityCheck notAllowed = line(checker.checks(TestData.verified(), TestData.drive(12.0, false), TODAY,
                placed), "Placement policy");
        EligibilityCheck lower = line(checker.checks(TestData.verified(), TestData.drive(6.5, true), TODAY,
                placed), "Placement policy");
        EligibilityCheck dream = line(checker.checks(TestData.verified(), TestData.drive(12.0, true), TODAY,
                placed), "Placement policy");

        assertFalse(notAllowed.met());
        assertEquals("placed at TCS (7 LPA)", notAllowed.yours());
        assertFalse(lower.met());
        assertEquals("placement policy: the package must be higher than your current offer (7 LPA)", lower.reason());
        assertTrue(dream.met());
    }

    @Test
    void notPlacedStudent_noPolicyLine() {
        PlacementRecord notPlaced = new PlacementRecord(5, "Ravi", "R1", "CSE", 2027, null);
        assertTrue(checker.checks(TestData.verified(), TestData.drive(), TODAY, notPlaced).stream()
                .noneMatch(c -> c.criterion().equals("Placement policy")));
    }
}
