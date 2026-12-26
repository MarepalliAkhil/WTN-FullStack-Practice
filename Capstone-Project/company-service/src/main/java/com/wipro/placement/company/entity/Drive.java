package com.wipro.placement.company.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

// A placement drive (job posting) of a company: job details, package, eligibility rules,
// benefits, selection rounds and the questions of the application form
@Entity
@Table(name = "drives")
public class Drive {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer driveId;

    // Many drives belong to one company (company_id foreign key)
    @ManyToOne(optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    // ---- job details ----
    @Column(nullable = false, length = 80)
    private String jobRole;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private JobType jobType;

    @Column(length = 80)
    private String jobLocation;

    @Enumerated(EnumType.STRING)
    @Column(length = 10)
    private WorkMode workMode;

    private Integer openings;

    private LocalDate joiningDate;

    @Column(length = 4000)
    private String description;

    // ---- package ----
    // CTC in lakhs per annum (LPA)
    @Column(nullable = false)
    private Double packageLpa;

    private Double baseSalaryLpa;

    // internships: stipend in rupees per month
    private Integer stipendPerMonth;

    // one-time joining bonus in rupees
    private Integer joiningBonus;

    // service agreement in months; 0 or empty = no bond
    private Integer bondMonths;

    // ---- eligibility rules ----
    @Column(nullable = false)
    private Double minCgpa;

    // highest number of active backlogs allowed
    @Column(nullable = false)
    private Integer maxBacklogs;

    @Column(nullable = false)
    private Integer graduationYear;

    // minimum 10th and 12th / diploma percentage; empty = no rule
    private Double minTenthPercent;

    private Double minTwelfthPercent;

    // skills the company looks for (shown to students, not a hard rule)
    @Column(length = 300)
    private String requiredSkills;

    // placement policy: may students who already accepted an offer apply? (only for a higher package)
    @Column(nullable = false)
    private boolean allowPlacedStudents;

    // allowed branches: one row per branch in the table drive_branches
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "drive_branches", joinColumns = @JoinColumn(name = "drive_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "branch", length = 10, nullable = false)
    private Set<Branch> branches = new HashSet<>();

    // ---- benefits: one row per benefit in the table drive_benefits ----
    @ElementCollection
    @CollectionTable(name = "drive_benefits", joinColumns = @JoinColumn(name = "drive_id"))
    @Column(name = "benefit", length = 80, nullable = false)
    private Set<String> benefits = new LinkedHashSet<>();

    // ---- selection process and application form ----
    @OneToMany(mappedBy = "drive", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("roundNo")
    private List<DriveRound> rounds = new ArrayList<>();

    @OneToMany(mappedBy = "drive", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("questionNo")
    private List<DriveQuestion> questions = new ArrayList<>();

    // must the student attach a resume when applying?
    @Column(nullable = false)
    private boolean resumeRequired = true;

    // ---- dates and status ----
    @Column(nullable = false)
    private LocalDate lastDateToApply;

    private LocalDate driveDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 12)
    private DriveStatus status;

    private LocalDateTime createdAt;

    public Drive() {
        this.createdAt = LocalDateTime.now();
    }

    public boolean isOpenForApplications(LocalDate today) {
        return status == DriveStatus.OPEN && !today.isAfter(lastDateToApply);
    }

    // replaces the rounds and keeps both sides of the relation in step
    public void replaceRounds(List<DriveRound> newRounds) {
        rounds.clear();
        for (DriveRound r : newRounds) {
            r.setDrive(this);
            rounds.add(r);
        }
    }

    public void replaceQuestions(List<DriveQuestion> newQuestions) {
        questions.clear();
        for (DriveQuestion q : newQuestions) {
            q.setDrive(this);
            questions.add(q);
        }
    }

    public Integer getDriveId() {
        return driveId;
    }

    public void setDriveId(Integer driveId) {
        this.driveId = driveId;
    }

    public Company getCompany() {
        return company;
    }

    public void setCompany(Company company) {
        this.company = company;
    }

    public String getJobRole() {
        return jobRole;
    }

    public void setJobRole(String jobRole) {
        this.jobRole = jobRole;
    }

    public JobType getJobType() {
        return jobType;
    }

    public void setJobType(JobType jobType) {
        this.jobType = jobType;
    }

    public String getJobLocation() {
        return jobLocation;
    }

    public void setJobLocation(String jobLocation) {
        this.jobLocation = jobLocation;
    }

    public WorkMode getWorkMode() {
        return workMode;
    }

    public void setWorkMode(WorkMode workMode) {
        this.workMode = workMode;
    }

    public Integer getOpenings() {
        return openings;
    }

    public void setOpenings(Integer openings) {
        this.openings = openings;
    }

    public LocalDate getJoiningDate() {
        return joiningDate;
    }

    public void setJoiningDate(LocalDate joiningDate) {
        this.joiningDate = joiningDate;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Double getPackageLpa() {
        return packageLpa;
    }

    public void setPackageLpa(Double packageLpa) {
        this.packageLpa = packageLpa;
    }

    public Double getBaseSalaryLpa() {
        return baseSalaryLpa;
    }

    public void setBaseSalaryLpa(Double baseSalaryLpa) {
        this.baseSalaryLpa = baseSalaryLpa;
    }

    public Integer getStipendPerMonth() {
        return stipendPerMonth;
    }

    public void setStipendPerMonth(Integer stipendPerMonth) {
        this.stipendPerMonth = stipendPerMonth;
    }

    public Integer getJoiningBonus() {
        return joiningBonus;
    }

    public void setJoiningBonus(Integer joiningBonus) {
        this.joiningBonus = joiningBonus;
    }

    public Integer getBondMonths() {
        return bondMonths;
    }

    public void setBondMonths(Integer bondMonths) {
        this.bondMonths = bondMonths;
    }

    public Double getMinCgpa() {
        return minCgpa;
    }

    public void setMinCgpa(Double minCgpa) {
        this.minCgpa = minCgpa;
    }

    public Integer getMaxBacklogs() {
        return maxBacklogs;
    }

    public void setMaxBacklogs(Integer maxBacklogs) {
        this.maxBacklogs = maxBacklogs;
    }

    public Integer getGraduationYear() {
        return graduationYear;
    }

    public void setGraduationYear(Integer graduationYear) {
        this.graduationYear = graduationYear;
    }

    public Double getMinTenthPercent() {
        return minTenthPercent;
    }

    public void setMinTenthPercent(Double minTenthPercent) {
        this.minTenthPercent = minTenthPercent;
    }

    public Double getMinTwelfthPercent() {
        return minTwelfthPercent;
    }

    public void setMinTwelfthPercent(Double minTwelfthPercent) {
        this.minTwelfthPercent = minTwelfthPercent;
    }

    public String getRequiredSkills() {
        return requiredSkills;
    }

    public void setRequiredSkills(String requiredSkills) {
        this.requiredSkills = requiredSkills;
    }

    public boolean isAllowPlacedStudents() {
        return allowPlacedStudents;
    }

    public void setAllowPlacedStudents(boolean allowPlacedStudents) {
        this.allowPlacedStudents = allowPlacedStudents;
    }

    public Set<Branch> getBranches() {
        return branches;
    }

    public void setBranches(Set<Branch> branches) {
        this.branches = branches;
    }

    public Set<String> getBenefits() {
        return benefits;
    }

    public void setBenefits(Set<String> benefits) {
        this.benefits = benefits;
    }

    public List<DriveRound> getRounds() {
        return rounds;
    }

    public List<DriveQuestion> getQuestions() {
        return questions;
    }

    public boolean isResumeRequired() {
        return resumeRequired;
    }

    public void setResumeRequired(boolean resumeRequired) {
        this.resumeRequired = resumeRequired;
    }

    public LocalDate getLastDateToApply() {
        return lastDateToApply;
    }

    public void setLastDateToApply(LocalDate lastDateToApply) {
        this.lastDateToApply = lastDateToApply;
    }

    public LocalDate getDriveDate() {
        return driveDate;
    }

    public void setDriveDate(LocalDate driveDate) {
        this.driveDate = driveDate;
    }

    public DriveStatus getStatus() {
        return status;
    }

    public void setStatus(DriveStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
