package com.wipro.studentservice.repository;

import com.wipro.studentservice.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StudentRepository extends JpaRepository<Student, Integer> {

    List<Student> findByDepartment(String department);

    boolean existsByEmailIgnoreCase(String email);
}
