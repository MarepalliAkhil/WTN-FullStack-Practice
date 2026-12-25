package com.wipro.monolith.department;

import com.wipro.monolith.common.NotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

// Department module: has NO dependency on other modules
@Service
public class DepartmentService {

    private final DepartmentRepository repository;

    public DepartmentService(DepartmentRepository repository) {
        this.repository = repository;
    }

    public List<Department> getAll() {
        return repository.findAll();
    }

    public Department getById(int id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException("Department", id));
    }

    public Department add(Department department) {
        department.setDepartmentId(null);
        return repository.save(department);
    }
}
