package com.wipro.placement.application.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// A student's application to a placement drive.
// studentId and driveId are ids in the other services (no foreign keys across databases).
// A SNAPSHOT of the profile (CGPA, backlogs, 10th, 12th, skills) and the resume used is stored when the
// student applies, so later profile changes do not change what the company received.
@Entity
@Table(name = "applications", uniqueConstraints = @UniqueConstraint(name = "uk_student_drive",
        columnNames = {"student_id", "drive_id"}))
public class JobApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer applicationId;

    @Column(name = "student_id", nullable = false)
    private Integer studentId;

    @Column(name = "drive_id", nullable = false)
    private Integer driveId;

    // ---- snapshot of the student when applying ----
    @Column(length = 60)
    private String studentName;

    @Column(length = 15)
    private String rollNumber;

    @Column(length = 100)
    private String email;

    @Column(length = 10)
    private String phone;

    @Column(length = 10)
    private String branch;

    private Integer graduationYear;

    private Double cgpa;

    private Integer backlogs;

    private Double tenthPercent;

    private Double twelfthPercent;

    @Column(length = 500)
    private String skills;

    // the resume chosen (or uploaded) for this application
    private Integer resumeId;

    @Column(length = 60)
    private String resumeTitle;

    // ---- copy of the drive ----
    @Column(length = 80)
    private String companyName;

    @Column(length = 80)
    private String jobRole;

    @Column(length = 15)
    private String jobType;

    private Double packageLpa;

    // ---- progress ----
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 12)
    private ApplicationStatus status;

    // 0 = applied, not yet shortlisted; 1..n = the selection round the student is in (or was in when rejected)
    @Column(nullable = false)
    private Integer currentRound = 0;

    @Column(length = 80)
    private String currentRoundName;

    @Enumerated(EnumType.STRING)
    @Column(length = 10)
    private OfferStatus offerStatus;

    private LocalDateTime offerRespondedAt;

    @Column(length = 300)
    private String remarks;

    private LocalDateTime appliedAt;

    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "application", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("questionNo")
    private List<ApplicationAnswer> answers = new ArrayList<>();

    public void addAnswer(ApplicationAnswer answer) {
        answer.setApplication(this);
        answers.add(answer);
    }

    // the stage as shown in the portal, for example "Round 2: Technical interview"
    public String stage() {
        return switch (status) {
            case APPLIED -> "Applied";
            case IN_PROCESS -> "Round " + currentRound + (currentRoundName == null ? "" : ": " + currentRoundName);
            case SELECTED -> offerStatus == OfferStatus.ACCEPTED ? "Offer accepted"
                    : offerStatus == OfferStatus.DECLINED ? "Offer declined" : "Selected (offer)";
            case REJECTED -> "Rejected";
            case WITHDRAWN -> "Withdrawn";
        };
    }

    public Integer getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(Integer applicationId) {
        this.applicationId = applicationId;
    }

    public Integer getStudentId() {
        return studentId;
    }

    public void setStudentId(Integer studentId) {
        this.studentId = studentId;
    }

    public Integer getDriveId() {
        return driveId;
    }

    public void setDriveId(Integer driveId) {
        this.driveId = driveId;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getRollNumber() {
        return rollNumber;
    }

    public void setRollNumber(String rollNumber) {
        this.rollNumber = rollNumber;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getBranch() {
        return branch;
    }

    public void setBranch(String branch) {
        this.branch = branch;
    }

    public Integer getGraduationYear() {
        return graduationYear;
    }

    public void setGraduationYear(Integer graduationYear) {
        this.graduationYear = graduationYear;
    }

    public Double getCgpa() {
        return cgpa;
    }

    public void setCgpa(Double cgpa) {
        this.cgpa = cgpa;
    }

    public Integer getBacklogs() {
        return backlogs;
    }

    public void setBacklogs(Integer backlogs) {
        this.backlogs = backlogs;
    }

    public Double getTenthPercent() {
        return tenthPercent;
    }

    public void setTenthPercent(Double tenthPercent) {
        this.tenthPercent = tenthPercent;
    }

    public Double getTwelfthPercent() {
        return twelfthPercent;
    }

    public void setTwelfthPercent(Double twelfthPercent) {
        this.twelfthPercent = twelfthPercent;
    }

    public String getSkills() {
        return skills;
    }

    public void setSkills(String skills) {
        this.skills = skills;
    }

    public Integer getResumeId() {
        return resumeId;
    }

    public void setResumeId(Integer resumeId) {
        this.resumeId = resumeId;
    }

    public String getResumeTitle() {
        return resumeTitle;
    }

    public void setResumeTitle(String resumeTitle) {
        this.resumeTitle = resumeTitle;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getJobRole() {
        return jobRole;
    }

    public void setJobRole(String jobRole) {
        this.jobRole = jobRole;
    }

    public String getJobType() {
        return jobType;
    }

    public void setJobType(String jobType) {
        this.jobType = jobType;
    }

    public Double getPackageLpa() {
        return packageLpa;
    }

    public void setPackageLpa(Double packageLpa) {
        this.packageLpa = packageLpa;
    }

    public ApplicationStatus getStatus() {
        return status;
    }

    public void setStatus(ApplicationStatus status) {
        this.status = status;
    }

    public Integer getCurrentRound() {
        return currentRound;
    }

    public void setCurrentRound(Integer currentRound) {
        this.currentRound = currentRound;
    }

    public String getCurrentRoundName() {
        return currentRoundName;
    }

    public void setCurrentRoundName(String currentRoundName) {
        this.currentRoundName = currentRoundName;
    }

    public OfferStatus getOfferStatus() {
        return offerStatus;
    }

    public void setOfferStatus(OfferStatus offerStatus) {
        this.offerStatus = offerStatus;
    }

    public LocalDateTime getOfferRespondedAt() {
        return offerRespondedAt;
    }

    public void setOfferRespondedAt(LocalDateTime offerRespondedAt) {
        this.offerRespondedAt = offerRespondedAt;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public LocalDateTime getAppliedAt() {
        return appliedAt;
    }

    public void setAppliedAt(LocalDateTime appliedAt) {
        this.appliedAt = appliedAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public List<ApplicationAnswer> getAnswers() {
        return answers;
    }
}
