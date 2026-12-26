package com.wipro.placement.application.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

// The student's answer to one of the company's questions. The question text is copied in,
// so the answer still makes sense if the drive is edited later.
@Entity
@Table(name = "application_answers")
public class ApplicationAnswer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer answerId;

    @JsonIgnore
    @ManyToOne(optional = false)
    @JoinColumn(name = "application_id", nullable = false)
    private JobApplication application;

    @Column(nullable = false)
    private Integer questionId;

    private Integer questionNo;

    @Column(nullable = false, length = 300)
    private String questionText;

    @Column(length = 1000)
    private String answer;

    public ApplicationAnswer() {
    }

    public ApplicationAnswer(Integer questionId, Integer questionNo, String questionText, String answer) {
        this.questionId = questionId;
        this.questionNo = questionNo;
        this.questionText = questionText;
        this.answer = answer;
    }

    public Integer getAnswerId() {
        return answerId;
    }

    public JobApplication getApplication() {
        return application;
    }

    public void setApplication(JobApplication application) {
        this.application = application;
    }

    public Integer getQuestionId() {
        return questionId;
    }

    public Integer getQuestionNo() {
        return questionNo;
    }

    public String getQuestionText() {
        return questionText;
    }

    public String getAnswer() {
        return answer;
    }
}
