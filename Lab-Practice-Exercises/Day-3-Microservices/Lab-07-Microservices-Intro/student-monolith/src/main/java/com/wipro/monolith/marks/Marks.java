package com.wipro.monolith.marks;

import com.wipro.monolith.course.Course;
import com.wipro.monolith.student.Student;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

// Depends on BOTH Student and Course: foreign keys to both tables
@Entity
@Table(name = "marks", uniqueConstraints = @UniqueConstraint(columnNames = {"student_id", "course_id"}))
public class Marks {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer marksId;

    @ManyToOne(optional = false)
    @JoinColumn(name = "student_id")
    private Student student;

    @ManyToOne(optional = false)
    @JoinColumn(name = "course_id")
    private Course course;

    private double score;

    public Marks() {
    }

    public Marks(Student student, Course course, double score) {
        this.student = student;
        this.course = course;
        this.score = score;
    }

    public Integer getMarksId() { return marksId; }
    public void setMarksId(Integer marksId) { this.marksId = marksId; }
    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }
    public Course getCourse() { return course; }
    public void setCourse(Course course) { this.course = course; }
    public double getScore() { return score; }
    public void setScore(double score) { this.score = score; }
}
