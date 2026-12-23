package com.wipro.student.service;

import com.wipro.student.entity.Student;
import com.wipro.student.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    public Optional<Student> getStudentById(int id) {
        return studentRepository.findById(id);
    }

    public Student addStudent(Student student) {
        student.setStudentId(null); // let MySQL generate the id
        return studentRepository.save(student);
    }

    public Optional<Student> updateStudent(int id, Student student) {
        if (!studentRepository.existsById(id)) {
            return Optional.empty();
        }
        student.setStudentId(id); // save() updates when the id already exists
        return Optional.of(studentRepository.save(student));
    }

    public boolean deleteStudent(int id) {
        if (!studentRepository.existsById(id)) {
            return false;
        }
        studentRepository.deleteById(id);
        return true;
    }

    public List<Student> getByDepartment(String department) {
        return studentRepository.findByDepartment(department);
    }

    public List<Student> getByName(String name) {
        return studentRepository.findByStudentName(name);
    }

    public List<Student> getByMarksGreaterThan(double marks) {
        return studentRepository.findByMarksGreaterThan(marks);
    }
}
