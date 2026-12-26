package com.wipro.placement.company.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

// A question the company asks in the application form, for example "Are you open to relocation?"
@Entity
@Table(name = "drive_questions")
public class DriveQuestion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer questionId;

    @ManyToOne(optional = false)
    @JoinColumn(name = "drive_id", nullable = false)
    private Drive drive;

    @Column(nullable = false)
    private Integer questionNo;

    @Column(nullable = false, length = 300)
    private String text;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private QuestionType type;

    // CHOICE only: the options separated by "|", for example "Bengaluru|Hyderabad|Any"
    @Column(length = 500)
    private String options;

    @Column(nullable = false)
    private boolean required;

    public DriveQuestion() {
    }

    public DriveQuestion(Integer questionNo, String text, QuestionType type, String options, boolean required) {
        this.questionNo = questionNo;
        this.text = text;
        this.type = type;
        this.options = options;
        this.required = required;
    }

    public Integer getQuestionId() {
        return questionId;
    }

    public Drive getDrive() {
        return drive;
    }

    public void setDrive(Drive drive) {
        this.drive = drive;
    }

    public Integer getQuestionNo() {
        return questionNo;
    }

    public String getText() {
        return text;
    }

    public QuestionType getType() {
        return type;
    }

    public String getOptions() {
        return options;
    }

    public boolean isRequired() {
        return required;
    }
}
