package com.wipro.monolith.marks;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MarksRepository extends JpaRepository<Marks, Integer> {

    List<Marks> findByStudentStudentId(Integer studentId);
}
