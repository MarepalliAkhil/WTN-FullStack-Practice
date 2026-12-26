package com.wipro.placement.application.dto;

import com.wipro.placement.application.entity.ApplicationStatus;
import com.wipro.placement.application.entity.JobApplication;
import com.wipro.placement.application.entity.OfferStatus;

import java.time.LocalDateTime;
import java.util.List;

// An application with the snapshot of the student, the resume, the answers and the current stage
public record ApplicationView(Integer applicationId, Integer studentId, Integer driveId, String studentName,
                              String rollNumber, String email, String phone, String branch, Integer graduationYear,
                              Double cgpa, Integer backlogs, Double tenthPercent, Double twelfthPercent,
                              String skills, Integer resumeId, String resumeTitle, String companyName,
                              String jobRole, String jobType, Double packageLpa, ApplicationStatus status,
                              Integer currentRound, String currentRoundName, String stage, OfferStatus offerStatus,
                              LocalDateTime offerRespondedAt, String remarks, LocalDateTime appliedAt,
                              LocalDateTime updatedAt, List<Answer> answers) {

    public record Answer(Integer questionId, Integer questionNo, String question, String answer) {
    }

    public static ApplicationView of(JobApplication a) {
        return new ApplicationView(a.getApplicationId(), a.getStudentId(), a.getDriveId(), a.getStudentName(),
                a.getRollNumber(), a.getEmail(), a.getPhone(), a.getBranch(), a.getGraduationYear(), a.getCgpa(),
                a.getBacklogs(), a.getTenthPercent(), a.getTwelfthPercent(), a.getSkills(), a.getResumeId(),
                a.getResumeTitle(), a.getCompanyName(), a.getJobRole(), a.getJobType(), a.getPackageLpa(),
                a.getStatus(), a.getCurrentRound(), a.getCurrentRoundName(), a.stage(), a.getOfferStatus(),
                a.getOfferRespondedAt(), a.getRemarks(), a.getAppliedAt(), a.getUpdatedAt(),
                a.getAnswers().stream().map(x -> new Answer(x.getQuestionId(), x.getQuestionNo(),
                        x.getQuestionText(), x.getAnswer())).toList());
    }
}
