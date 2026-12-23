package com.wipro.student.controller;

import com.wipro.student.dto.DepartmentReport;
import com.wipro.student.dto.StudentRequest;
import com.wipro.student.entity.Student;
import com.wipro.student.service.StudentService;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    // GET /students?page=0&size=3&sortBy=marks&direction=desc
    @GetMapping
    public Page<Student> getStudentsPage(@RequestParam(defaultValue = "0") int page,
                                         @RequestParam(defaultValue = "5") int size,
                                         @RequestParam(defaultValue = "studentId") String sortBy,
                                         @RequestParam(defaultValue = "asc") String direction) {
        return studentService.getStudentsPage(page, size, sortBy, direction);
    }

    @GetMapping("/sorted/name")
    public List<Student> getSortedByName() {
        return studentService.getSortedByName();
    }

    @GetMapping("/sorted/marks")
    public List<Student> getSortedByMarks() {
        return studentService.getSortedByMarks();
    }

    // GET /students/department/CSE?page=0&size=2
    @GetMapping("/department/{department}")
    public Page<Student> getByDepartment(@PathVariable String department,
                                         @RequestParam(defaultValue = "0") int page,
                                         @RequestParam(defaultValue = "5") int size) {
        return studentService.getByDepartment(department, page, size);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Student> getStudentById(@PathVariable int id) {
        return studentService.getStudentById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Student> addStudent(@RequestBody StudentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(studentService.addStudent(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Student> updateStudent(@PathVariable int id, @RequestBody StudentRequest request) {
        return studentService.updateStudent(id, request)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable int id) {
        if (!studentService.deleteStudent(id)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }

    // ---------- JPQL queries ----------

    // GET /students/marks-between?min=70&max=90
    @GetMapping("/marks-between")
    public List<Student> getByMarksBetween(@RequestParam double min, @RequestParam double max) {
        return studentService.getByMarksBetween(min, max);
    }

    @GetMapping("/course/{courseName}")
    public List<Student> getByCourse(@PathVariable String courseName) {
        return studentService.getByCourse(courseName);
    }

    @GetMapping("/city/{city}")
    public List<Student> getByCity(@PathVariable String city) {
        return studentService.getByCity(city);
    }

    @GetMapping("/report/departments")
    public List<DepartmentReport> getDepartmentReport() {
        return studentService.getDepartmentReport();
    }

    @GetMapping("/topper")
    public List<Student> getTopper() {
        return studentService.getTopper();
    }
}
