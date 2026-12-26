package com.wipro.studentservice.controller;

import com.wipro.studentservice.dto.StudentCourses;
import com.wipro.studentservice.entity.Student;
import com.wipro.studentservice.service.StudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Students", description = "Student REST API")
@RestController
@RequestMapping("/students")
public class StudentController {

    private final StudentService service;

    public StudentController(StudentService service) {
        this.service = service;
    }

    @Operation(summary = "Get all students")
    @GetMapping
    public List<Student> getAll() {
        return service.getAll();
    }

    @Operation(summary = "Get one by id")
    @GetMapping("/{id}")
    public Student getById(@PathVariable int id) {
        return service.getById(id);
    }

    @Operation(summary = "Find by department")
    @GetMapping("/department/{department}")
    public List<Student> findByDepartment(@PathVariable String department) {
        return service.findByDepartment(department);
    }

    @Operation(summary = "Add")
    @PostMapping
    public ResponseEntity<Student> add(@Valid @RequestBody Student student) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.add(student));
    }

    @Operation(summary = "Update")
    @PutMapping("/{id}")
    public Student update(@PathVariable int id, @Valid @RequestBody Student student) {
        return service.update(id, student);
    }

    @Operation(summary = "Delete")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable int id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
    @Operation(summary = "Courses of the student's department (calls Course Service, protected by a circuit breaker)")
    @GetMapping("/{id}/courses")
    public StudentCourses getCourses(@PathVariable int id) {
        return service.getCoursesOfStudent(id);
    }
}
