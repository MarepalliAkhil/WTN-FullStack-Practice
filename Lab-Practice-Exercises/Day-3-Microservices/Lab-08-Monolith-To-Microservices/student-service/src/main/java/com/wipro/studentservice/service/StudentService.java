package com.wipro.studentservice.service;

import com.wipro.studentservice.entity.Student;
import com.wipro.studentservice.exception.NotFoundException;
import com.wipro.studentservice.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StudentService {

    private final StudentRepository repository;

    public StudentService(StudentRepository repository) {
        this.repository = repository;
    }

    public List<Student> getAll() {
        return repository.findAll();
    }

    public Student getById(int id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException(id));
    }

    public List<Student> findByDepartment(String department) {
        return repository.findByDepartment(department);
    }

    public Student add(Student student) {
        student.setStudentId(null);
        return repository.save(student);
    }

    public Student update(int id, Student student) {
        getById(id);
        student.setStudentId(id);
        return repository.save(student);
    }

    public void delete(int id) {
        getById(id);
        repository.deleteById(id);
    }
}
