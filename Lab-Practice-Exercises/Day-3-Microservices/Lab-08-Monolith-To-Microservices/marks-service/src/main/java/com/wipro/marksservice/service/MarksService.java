package com.wipro.marksservice.service;

import com.wipro.marksservice.entity.Marks;
import com.wipro.marksservice.exception.NotFoundException;
import com.wipro.marksservice.repository.MarksRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MarksService {

    private final MarksRepository repository;

    public MarksService(MarksRepository repository) {
        this.repository = repository;
    }

    public List<Marks> getAll() {
        return repository.findAll();
    }

    public Marks getById(int id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException(id));
    }

    public List<Marks> findByStudentId(Integer studentId) {
        return repository.findByStudentId(studentId);
    }

    public Marks add(Marks marks) {
        marks.setMarksId(null);
        return repository.save(marks);
    }

    public Marks update(int id, Marks marks) {
        getById(id);
        marks.setMarksId(id);
        return repository.save(marks);
    }

    public void delete(int id) {
        getById(id);
        repository.deleteById(id);
    }
}
