package com.wipro.courseservice.controller;

import com.wipro.courseservice.entity.Course;
import com.wipro.courseservice.service.CourseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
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
import java.util.Map;

@Tag(name = "Courses", description = "Course REST API")
@RestController
@RequestMapping("/courses")
public class CourseController {

    private final CourseService service;

    public CourseController(CourseService service) {
        this.service = service;
    }

    // Shows which instance answered: used to see LoadBalancer spread calls over 2 instances
    @Value("${server.port}")
    private String port;

    @Operation(summary = "Which instance of this service answered")
    @GetMapping("/instance")
    public Map<String, String> instance() {
        return Map.of("service", "course-service", "port", port);
    }

    @Operation(summary = "Get all courses")
    @GetMapping
    public List<Course> getAll() {
        return service.getAll();
    }

    @Operation(summary = "Get one by id")
    @GetMapping("/{id}")
    public Course getById(@PathVariable int id) {
        return service.getById(id);
    }

    @Operation(summary = "Find by department")
    @GetMapping("/department/{department}")
    public List<Course> findByDepartment(@PathVariable String department) {
        return service.findByDepartment(department);
    }

    @Operation(summary = "Add")
    @PostMapping
    public ResponseEntity<Course> add(@Valid @RequestBody Course course) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.add(course));
    }

    @Operation(summary = "Update")
    @PutMapping("/{id}")
    public Course update(@PathVariable int id, @Valid @RequestBody Course course) {
        return service.update(id, course);
    }

    @Operation(summary = "Delete")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable int id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
