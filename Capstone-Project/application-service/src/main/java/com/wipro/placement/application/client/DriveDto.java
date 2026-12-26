package com.wipro.placement.application.client;

import java.time.LocalDate;
import java.util.List;

// A placement drive as returned by Company Service (only the fields this service uses)
public record DriveDto(Integer driveId, Integer companyId, String companyName, String jobRole, String jobType,
                       String jobLocation, String workMode, Integer openings, Double packageLpa,
                       Integer stipendPerMonth, Integer bondMonths, Double minCgpa, Integer maxBacklogs,
                       Integer graduationYear, Double minTenthPercent, Double minTwelfthPercent,
                       String requiredSkills, boolean allowPlacedStudents, List<String> branches,
                       List<String> benefits, List<Round> rounds, List<Question> questions, Boolean resumeRequired,
                       LocalDate lastDateToApply, LocalDate driveDate, String status) {

    public record Round(Integer roundNo, String name, String mode, LocalDate roundDate, String venue) {
    }

    public record Question(Integer questionId, Integer questionNo, String text, String type, List<String> options,
                           boolean required) {
    }

    public List<Round> roundList() {
        return rounds == null ? List.of() : rounds;
    }

    public List<Question> questionList() {
        return questions == null ? List.of() : questions;
    }

    public boolean needsResume() {
        return resumeRequired == null || resumeRequired;
    }
}
