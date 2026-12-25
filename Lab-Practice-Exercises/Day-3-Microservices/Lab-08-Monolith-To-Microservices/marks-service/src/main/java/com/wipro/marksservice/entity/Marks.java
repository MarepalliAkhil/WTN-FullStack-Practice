package com.wipro.marksservice.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

// studentId and courseId are plain numbers, NOT foreign keys:
// the students and courses live in other services' databases.
@Entity
@Table(name = "marks")
public class Marks {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer marksId;

    @NotNull(message = "studentId is required")
    private Integer studentId;

    @NotNull(message = "courseId is required")
    private Integer courseId;

    @NotNull(message = "Score is required")
    @DecimalMin(value = "0", message = "Score must be between 0 and 100")
    @DecimalMax(value = "100", message = "Score must be between 0 and 100")
    private Double score;

    public Marks() {
    }

    public Marks(Integer studentId, Integer courseId, Double score) {
        this.studentId = studentId;
        this.courseId = courseId;
        this.score = score;
    }

    public Integer getMarksId() {
        return marksId;
    }

    public void setMarksId(Integer marksId) {
        this.marksId = marksId;
    }

    public Integer getStudentId() {
        return studentId;
    }

    public void setStudentId(Integer studentId) {
        this.studentId = studentId;
    }

    public Integer getCourseId() {
        return courseId;
    }

    public void setCourseId(Integer courseId) {
        this.courseId = courseId;
    }

    public Double getScore() {
        return score;
    }

    public void setScore(Double score) {
        this.score = score;
    }
}
