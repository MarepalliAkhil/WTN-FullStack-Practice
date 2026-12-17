package com.wipro.student.service;

import com.wipro.student.model.Student;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

// Students are kept in memory today. MySQL is added on Day 02.
@Service
public class StudentService {

    private final Map<Integer, Student> students = new ConcurrentHashMap<>();
    private final AtomicInteger nextId = new AtomicInteger(1);

    public StudentService() {
        addStudent(new Student(0, "Ravi Kumar", "CSE", "ravi@example.com", 85));
        addStudent(new Student(0, "Priya Sharma", "ECE", "priya@example.com", 91.5));
    }

    public List<Student> getAllStudents() {
        return new ArrayList<>(students.values());
    }

    // Returns null when the student does not exist
    public Student getStudentById(int id) {
        return students.get(id);
    }

    public Student addStudent(Student student) {
        student.setStudentId(nextId.getAndIncrement());
        students.put(student.getStudentId(), student);
        return student;
    }

    // Returns null when the student does not exist
    public Student updateStudent(int id, Student student) {
        student.setStudentId(id);
        return students.replace(id, student) == null ? null : student;
    }

    // Returns false when the student does not exist
    public boolean deleteStudent(int id) {
        return students.remove(id) != null;
    }
}
