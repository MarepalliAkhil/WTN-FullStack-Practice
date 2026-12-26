package com.wipro.studentservice.service;

import com.wipro.studentservice.dto.StudentCourses;
import com.wipro.studentservice.entity.Student;
import com.wipro.studentservice.event.StudentEventProducer;
import com.wipro.studentservice.exception.NotFoundException;
import com.wipro.studentservice.repository.StudentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class StudentService {

    private final StudentRepository repository;
    private final CourseLookupService courseLookupService;
    private final StudentEventProducer eventProducer;

    public StudentService(StudentRepository repository, CourseLookupService courseLookupService, StudentEventProducer eventProducer) {
        this.repository = repository;
        this.courseLookupService = courseLookupService;
        this.eventProducer = eventProducer;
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
        if (repository.existsByEmailIgnoreCase(student.getEmail())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email " + student.getEmail() + " is already used");
        }
        student.setStudentId(null);
        Student saved = repository.save(student);
        eventProducer.studentRegistered(saved); // publish to Kafka
        return saved;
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

    public StudentCourses getCoursesOfStudent(int id) {
        return courseLookupService.coursesFor(getById(id));
    }
}
