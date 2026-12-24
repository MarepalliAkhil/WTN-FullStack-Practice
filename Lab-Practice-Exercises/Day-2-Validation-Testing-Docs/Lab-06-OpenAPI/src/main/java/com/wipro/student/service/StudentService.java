package com.wipro.student.service;

import com.wipro.student.entity.Student;
import com.wipro.student.exception.DuplicateStudentException;
import com.wipro.student.exception.InvalidMarksException;
import com.wipro.student.exception.StudentNotFoundException;
import com.wipro.student.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    public Student getStudentById(int id) {
        return studentRepository.findById(id).orElseThrow(() -> new StudentNotFoundException(id));
    }

    public Student addStudent(Student student) {
        if (studentRepository.existsByEmailIgnoreCase(student.getEmail())) {
            throw new DuplicateStudentException(student.getEmail());
        }
        student.setStudentId(null);
        return studentRepository.save(student);
    }

    public Student updateStudent(int id, Student student) {
        getStudentById(id); // throws StudentNotFoundException if missing
        if (studentRepository.existsByEmailIgnoreCaseAndStudentIdNot(student.getEmail(), id)) {
            throw new DuplicateStudentException(student.getEmail());
        }
        student.setStudentId(id);
        return studentRepository.save(student);
    }

    // Only the marks change; the value is checked here and InvalidMarksException is thrown
    public Student updateMarks(int id, double marks) {
        if (marks < 0 || marks > 100) {
            throw new InvalidMarksException(marks);
        }
        Student student = getStudentById(id);
        student.setMarks(marks);
        return studentRepository.save(student);
    }

    public void deleteStudent(int id) {
        getStudentById(id);
        studentRepository.deleteById(id);
    }
}
