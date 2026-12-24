package com.wipro.student.controller;

import com.wipro.student.entity.Student;
import com.wipro.student.exception.ErrorResponse;
import com.wipro.student.service.StudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// Exercises 2 and 3: every endpoint is documented with a summary, description, parameters,
// response codes and response schemas.
@Tag(name = "Students", description = "Create, read, update and delete students")
@RestController
@RequestMapping("/students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    // ---------- GET APIs ----------

    @Operation(summary = "Get all students", description = "Returns every student stored in MySQL.")
    @ApiResponse(responseCode = "200", description = "List of students",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = Student.class))))
    @GetMapping
    public List<Student> getAllStudents() {
        return studentService.getAllStudents();
    }

    @Operation(summary = "Get a student by id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Student found",
                    content = @Content(schema = @Schema(implementation = Student.class))),
            @ApiResponse(responseCode = "404", description = "No student with this id",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "400", description = "The id is not a number",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/{id}")
    public Student getStudentById(
            @Parameter(description = "Student id", example = "1", required = true) @PathVariable int id) {
        return studentService.getStudentById(id);
    }

    // ---------- POST APIs ----------

    @Operation(summary = "Add a new student",
            description = "Name and department cannot be empty, email must be valid and unique, marks must be 0 to 100.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Student created",
                    content = @Content(schema = @Schema(implementation = Student.class))),
            @ApiResponse(responseCode = "400", description = "Validation failed (see fieldErrors)",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Email already used by another student",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping
    public ResponseEntity<Student> addStudent(@Valid @RequestBody Student student) {
        return ResponseEntity.status(HttpStatus.CREATED).body(studentService.addStudent(student));
    }

    // ---------- PUT APIs ----------

    @Operation(summary = "Update a student", description = "Replaces all fields of the student.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Student updated",
                    content = @Content(schema = @Schema(implementation = Student.class))),
            @ApiResponse(responseCode = "400", description = "Validation failed",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "No student with this id",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Email already used by another student",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PutMapping("/{id}")
    public Student updateStudent(
            @Parameter(description = "Student id", example = "1", required = true) @PathVariable int id,
            @Valid @RequestBody Student student) {
        return studentService.updateStudent(id, student);
    }

    @Operation(summary = "Change only the marks of a student")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Marks updated",
                    content = @Content(schema = @Schema(implementation = Student.class))),
            @ApiResponse(responseCode = "400", description = "Marks outside 0-100 (InvalidMarksException)",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "No student with this id",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PatchMapping("/{id}/marks")
    public Student updateMarks(
            @Parameter(description = "Student id", example = "1", required = true) @PathVariable int id,
            @Parameter(description = "New marks, 0 to 100", example = "95", required = true) @RequestParam double value) {
        return studentService.updateMarks(id, value);
    }

    // ---------- DELETE APIs ----------

    @Operation(summary = "Delete a student")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Student deleted", content = @Content),
            @ApiResponse(responseCode = "404", description = "No student with this id",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(
            @Parameter(description = "Student id", example = "1", required = true) @PathVariable int id) {
        studentService.deleteStudent(id);
        return ResponseEntity.noContent().build();
    }
}
