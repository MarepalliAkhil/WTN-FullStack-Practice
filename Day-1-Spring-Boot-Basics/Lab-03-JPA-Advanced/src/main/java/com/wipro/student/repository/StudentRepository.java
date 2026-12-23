package com.wipro.student.repository;

import com.wipro.student.dto.DepartmentReport;
import com.wipro.student.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface StudentRepository extends JpaRepository<Student, Integer> {

    // Exercise 1: students of one department, page by page
    // (department.name -> Spring joins the departments table)
    Page<Student> findByDepartmentName(String departmentName, Pageable pageable);

    // ---------- Exercise 3: custom JPQL queries ----------
    // JPQL uses class and field names (Student, marks), not table and column names.

    @Query("SELECT s FROM Student s WHERE s.marks BETWEEN :min AND :max ORDER BY s.marks DESC")
    List<Student> findByMarksBetween(@Param("min") double min, @Param("max") double max);

    @Query("SELECT s FROM Student s JOIN s.courses c WHERE c.courseName = :courseName")
    List<Student> findByCourseName(@Param("courseName") String courseName);

    @Query("SELECT s FROM Student s WHERE s.address.city = :city")
    List<Student> findByCity(@Param("city") String city);

    @Query("SELECT new com.wipro.student.dto.DepartmentReport(d.name, COUNT(s), AVG(s.marks)) "
            + "FROM Student s JOIN s.department d GROUP BY d.name ORDER BY d.name")
    List<DepartmentReport> getDepartmentReport();

    @Query("SELECT s FROM Student s WHERE s.marks = (SELECT MAX(s2.marks) FROM Student s2)")
    List<Student> findTopper();
}
