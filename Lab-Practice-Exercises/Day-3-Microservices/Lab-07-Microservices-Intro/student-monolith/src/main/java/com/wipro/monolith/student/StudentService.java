package com.wipro.monolith.student;

import com.wipro.monolith.common.NotFoundException;
import com.wipro.monolith.department.DepartmentService;
import org.springframework.stereotype.Service;

import java.util.List;

// Student module depends on the Department module (direct Java call to DepartmentService)
@Service
public class StudentService {

    private final StudentRepository repository;
    private final DepartmentService departmentService;

    public StudentService(StudentRepository repository, DepartmentService departmentService) {
        this.repository = repository;
        this.departmentService = departmentService;
    }

    public List<Student> getAll() {
        return repository.findAll();
    }

    public Student getById(int id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException("Student", id));
    }

    public List<Student> getByDepartment(int departmentId) {
        departmentService.getById(departmentId); // 404 if the department does not exist
        return repository.findByDepartmentDepartmentId(departmentId);
    }

    public Student add(StudentRequest request) {
        Student student = new Student(request.studentName(), request.email(), departmentService.getById(request.departmentId()));
        return repository.save(student);
    }
}
