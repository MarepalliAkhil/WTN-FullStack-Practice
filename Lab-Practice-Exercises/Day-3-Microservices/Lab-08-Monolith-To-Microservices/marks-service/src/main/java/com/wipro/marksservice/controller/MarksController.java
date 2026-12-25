package com.wipro.marksservice.controller;

import com.wipro.marksservice.entity.Marks;
import com.wipro.marksservice.service.MarksService;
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

// Exercise 2: this service's own REST controller
@RestController
@RequestMapping("/marks")
public class MarksController {

    private final MarksService service;

    public MarksController(MarksService service) {
        this.service = service;
    }

    @GetMapping
    public List<Marks> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public Marks getById(@PathVariable int id) {
        return service.getById(id);
    }

    @GetMapping("/student/{studentId}")
    public List<Marks> findByStudentId(@PathVariable int studentId) {
        return service.findByStudentId(studentId);
    }

    @PostMapping
    public ResponseEntity<Marks> add(@Valid @RequestBody Marks marks) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.add(marks));
    }

    @PutMapping("/{id}")
    public Marks update(@PathVariable int id, @Valid @RequestBody Marks marks) {
        return service.update(id, marks);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable int id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
