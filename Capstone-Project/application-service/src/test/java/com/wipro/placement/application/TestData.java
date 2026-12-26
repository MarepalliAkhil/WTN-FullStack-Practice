package com.wipro.placement.application;

import com.wipro.placement.application.client.DriveDto;
import com.wipro.placement.application.client.StudentDto;

import java.time.LocalDate;
import java.util.List;

// Ready-made students and drives for the unit tests ("today" in the tests is 1 January 2027)
public final class TestData {

    private TestData() {
    }

    public static StudentDto student(String status, double cgpa, int backlogs) {
        return new StudentDto(5, "2300032442", "Ravi Kumar", "ravi@university.edu", "9876543210", "CSE", 2027,
                cgpa, backlogs, 88.0, 91.0, "Java, SQL", status);
    }

    public static StudentDto verified() {
        return student("VERIFIED", 8.4, 0);
    }

    // Infosys, OPEN until 15 Jan 2027, CSE/IT, CGPA 6.5, 0 backlogs, 10th >= 60, three rounds, two questions
    public static DriveDto drive(double packageLpa, boolean allowPlaced) {
        return new DriveDto(3, 1, "Infosys", "Systems Engineer", "FULL_TIME", "Bengaluru", "ON_SITE", 50, packageLpa,
                null, 12, 6.5, 0, 2027, 60.0, null, "Java", allowPlaced, List.of("CSE", "IT"),
                List.of("Health insurance"),
                List.of(new DriveDto.Round(1, "Online test", "ONLINE", LocalDate.of(2027, 1, 20), null),
                        new DriveDto.Round(2, "Technical interview", "OFFLINE", LocalDate.of(2027, 1, 22), "Block C"),
                        new DriveDto.Round(3, "HR interview", "OFFLINE", null, null)),
                List.of(new DriveDto.Question(11, 1, "Are you open to relocation?", "YES_NO", List.of(), true),
                        new DriveDto.Question(12, 2, "Preferred city", "CHOICE", List.of("Bengaluru", "Pune"), false)),
                true, LocalDate.of(2027, 1, 15), LocalDate.of(2027, 1, 20), "OPEN");
    }

    public static DriveDto drive() {
        return drive(6.5, false);
    }
}
