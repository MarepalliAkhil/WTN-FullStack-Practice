package com.wipro.marksservice.controller;

import com.wipro.marksservice.dto.ReportCard;
import com.wipro.marksservice.entity.Marks;
import com.wipro.marksservice.entity.MarksSheet;
import com.wipro.marksservice.service.MarksService;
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
import java.util.Map;

@Tag(name = "Markss", description = "Marks REST API")
@RestController
@RequestMapping("/marks")
public class MarksController {

    private final MarksService service;

    public MarksController(MarksService service) {
        this.service = service;
    }

    @Operation(summary = "Get all marks")
    @GetMapping
    public List<Marks> getAll() {
        return service.getAll();
    }

    @Operation(summary = "Get one by id")
    @GetMapping("/{id}")
    public Marks getById(@PathVariable int id) {
        return service.getById(id);
    }

    @Operation(summary = "Find by studentId")
    @GetMapping("/student/{studentId}")
    public List<Marks> findByStudentId(@PathVariable int studentId) {
        return service.findByStudentId(studentId);
    }

    @Operation(summary = "Add")
    @PostMapping
    public ResponseEntity<Marks> add(@Valid @RequestBody Marks marks) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.add(marks));
    }

    @Operation(summary = "Update")
    @PutMapping("/{id}")
    public Marks update(@PathVariable int id, @Valid @RequestBody Marks marks) {
        return service.update(id, marks);
    }

    @Operation(summary = "Delete")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable int id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Report card: marks + student and course details from the other services")
    @GetMapping("/report/{studentId}")
    public ReportCard reportCard(@PathVariable int studentId) {
        return service.reportCard(studentId);
    }

    @Operation(summary = "Which Course Service instance answered (LoadBalancer demo)")
    @GetMapping("/course-service-instance")
    public Map<String, String> courseServiceInstance() {
        return service.courseServiceInstance();
    }

    @Operation(summary = "Marks sheets opened from Kafka student-registration events")
    @GetMapping("/sheets")
    public List<MarksSheet> marksSheets() {
        return service.getMarksSheets();
    }
}
