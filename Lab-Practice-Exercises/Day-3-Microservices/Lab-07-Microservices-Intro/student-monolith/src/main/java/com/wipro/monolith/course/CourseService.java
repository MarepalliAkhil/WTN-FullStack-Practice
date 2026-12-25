package com.wipro.monolith.course;

import com.wipro.monolith.common.NotFoundException;
import com.wipro.monolith.department.DepartmentService;
import org.springframework.stereotype.Service;

import java.util.List;

// Course module depends on the Department module
@Service
public class CourseService {

    private final CourseRepository repository;
    private final DepartmentService departmentService;

    public CourseService(CourseRepository repository, DepartmentService departmentService) {
        this.repository = repository;
        this.departmentService = departmentService;
    }

    public List<Course> getAll() {
        return repository.findAll();
    }

    public Course getById(int id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException("Course", id));
    }

    public Course add(CourseRequest request) {
        return repository.save(new Course(request.courseName(), request.credits(), departmentService.getById(request.departmentId())));
    }
}
