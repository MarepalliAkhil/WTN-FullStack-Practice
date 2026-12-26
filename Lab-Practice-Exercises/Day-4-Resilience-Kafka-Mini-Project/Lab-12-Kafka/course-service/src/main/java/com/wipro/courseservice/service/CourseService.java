package com.wipro.courseservice.service;

import com.wipro.courseservice.entity.Course;
import com.wipro.courseservice.exception.NotFoundException;
import com.wipro.courseservice.repository.CourseRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CourseService {

    private final CourseRepository repository;

    public CourseService(CourseRepository repository) {
        this.repository = repository;
    }

    public List<Course> getAll() {
        return repository.findAll();
    }

    public Course getById(int id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException(id));
    }

    public List<Course> findByDepartment(String department) {
        return repository.findByDepartment(department);
    }

    public Course add(Course course) {
        course.setCourseId(null);
        return repository.save(course);
    }

    public Course update(int id, Course course) {
        getById(id);
        course.setCourseId(id);
        return repository.save(course);
    }

    public void delete(int id) {
        getById(id);
        repository.deleteById(id);
    }
}
