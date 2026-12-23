package com.wipro.student.repository;

import com.wipro.student.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// JpaRepository already gives save(), findAll(), findById() and deleteById().
// Spring writes the SQL for the methods below from their names.
public interface StudentRepository extends JpaRepository<Student, Integer> {

    // SELECT * FROM students WHERE department = ?
    List<Student> findByDepartment(String department);

    // SELECT * FROM students WHERE student_name = ?
    List<Student> findByStudentName(String studentName);

    // SELECT * FROM students WHERE marks > ?
    List<Student> findByMarksGreaterThan(double marks);
}
