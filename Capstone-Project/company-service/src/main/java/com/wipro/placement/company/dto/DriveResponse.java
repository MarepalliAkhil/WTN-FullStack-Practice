package com.wipro.placement.company.dto;

import com.wipro.placement.company.entity.Branch;
import com.wipro.placement.company.entity.Drive;
import com.wipro.placement.company.entity.DriveQuestion;
import com.wipro.placement.company.entity.DriveRound;
import com.wipro.placement.company.entity.DriveStatus;
import com.wipro.placement.company.entity.JobType;
import com.wipro.placement.company.entity.QuestionType;
import com.wipro.placement.company.entity.RoundMode;
import com.wipro.placement.company.entity.WorkMode;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

public record DriveResponse(Integer driveId, Integer companyId, String companyName, String companyWebsite,
                            String jobRole, JobType jobType, String jobLocation, WorkMode workMode, Integer openings,
                            LocalDate joiningDate, String description,
                            Double packageLpa, Double baseSalaryLpa, Integer stipendPerMonth, Integer joiningBonus,
                            Integer bondMonths,
                            Double minCgpa, Integer maxBacklogs, Integer graduationYear, Double minTenthPercent,
                            Double minTwelfthPercent, String requiredSkills, boolean allowPlacedStudents,
                            List<Branch> branches, List<String> benefits, List<Round> rounds,
                            List<Question> questions, boolean resumeRequired,
                            LocalDate lastDateToApply, LocalDate driveDate, DriveStatus status,
                            LocalDateTime createdAt) {

    public record Round(Integer roundNo, String name, RoundMode mode, LocalDate roundDate, String venue) {
        static Round of(DriveRound r) {
            return new Round(r.getRoundNo(), r.getName(), r.getMode(), r.getRoundDate(), r.getVenue());
        }
    }

    public record Question(Integer questionId, Integer questionNo, String text, QuestionType type,
                           List<String> options, boolean required) {
        static Question of(DriveQuestion q) {
            List<String> options = q.getOptions() == null ? List.of() : Arrays.asList(q.getOptions().split("\\|"));
            return new Question(q.getQuestionId(), q.getQuestionNo(), q.getText(), q.getType(), options,
                    q.isRequired());
        }
    }

    public static DriveResponse of(Drive d) {
        return new DriveResponse(d.getDriveId(), d.getCompany().getCompanyId(), d.getCompany().getName(),
                d.getCompany().getWebsite(), d.getJobRole(), d.getJobType(), d.getJobLocation(), d.getWorkMode(),
                d.getOpenings(), d.getJoiningDate(), d.getDescription(),
                d.getPackageLpa(), d.getBaseSalaryLpa(), d.getStipendPerMonth(), d.getJoiningBonus(),
                d.getBondMonths(),
                d.getMinCgpa(), d.getMaxBacklogs(), d.getGraduationYear(), d.getMinTenthPercent(),
                d.getMinTwelfthPercent(), d.getRequiredSkills(), d.isAllowPlacedStudents(),
                d.getBranches().stream().sorted().toList(), List.copyOf(d.getBenefits()),
                d.getRounds().stream().map(Round::of).toList(),
                d.getQuestions().stream().map(Question::of).toList(), d.isResumeRequired(),
                d.getLastDateToApply(), d.getDriveDate(), d.getStatus(), d.getCreatedAt());
    }
}
