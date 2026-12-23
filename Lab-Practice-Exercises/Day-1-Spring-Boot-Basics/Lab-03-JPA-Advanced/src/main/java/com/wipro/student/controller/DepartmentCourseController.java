package com.wipro.student.controller;

import com.wipro.student.entity.Course;
import com.wipro.student.entity.Department;
import com.wipro.student.entity.Student;
import com.wipro.student.service.StudentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class DepartmentCourseController {

    private final StudentService studentService;

    public DepartmentCourseController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping("/departments")
    public List<Department> getDepartments() {
        return studentService.getAllDepartments();
    }

    // One-to-Many: all students of one department
    @GetMapping("/departments/{id}/students")
    public ResponseEntity<List<Student>> getStudentsOfDepartment(@PathVariable int id) {
        return studentService.getStudentsOfDepartment(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/courses")
    public List<Course> getCourses() {
        return studentService.getAllCourses();
    }
}
