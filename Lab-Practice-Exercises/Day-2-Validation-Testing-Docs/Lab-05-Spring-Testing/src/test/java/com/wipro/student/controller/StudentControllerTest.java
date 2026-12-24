package com.wipro.student.controller;

import com.wipro.student.entity.Student;
import com.wipro.student.exception.DuplicateStudentException;
import com.wipro.student.exception.InvalidMarksException;
import com.wipro.student.exception.StudentNotFoundException;
import com.wipro.student.service.StudentService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Exercise 4: tests of the REST endpoints with MockMvc.
// @WebMvcTest starts only the web layer: the controller, @ControllerAdvice, JSON conversion and @Valid.
// MockMvc sends fake HTTP requests, so no server port and no database are needed.
@WebMvcTest(StudentController.class)
class StudentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StudentService studentService; // the service is a mock inside the Spring context

    private Student student(int id, String name, String email, double marks) {
        Student s = new Student(name, "CSE", email, marks);
        s.setStudentId(id);
        return s;
    }

    @Test
    @DisplayName("GET /students returns 200 and the list as JSON")
    void getAll() throws Exception {
        when(studentService.getAllStudents()).thenReturn(List.of(
                student(1, "Ravi Kumar", "ravi@example.com", 85), student(2, "Kiran Rao", "kiran@example.com", 72)));

        mockMvc.perform(get("/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].studentName").value("Ravi Kumar"))
                .andExpect(jsonPath("$[1].marks").value(72.0));
    }

    @Test
    @DisplayName("GET /students/1 returns 200 and the student")
    void getById() throws Exception {
        when(studentService.getStudentById(1)).thenReturn(student(1, "Ravi Kumar", "ravi@example.com", 85));

        mockMvc.perform(get("/students/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentId").value(1))
                .andExpect(jsonPath("$.email").value("ravi@example.com"));
    }

    @Test
    @DisplayName("GET /students/99 returns 404 with the error JSON")
    void getById_notFound() throws Exception {
        when(studentService.getStudentById(99)).thenThrow(new StudentNotFoundException(99));

        mockMvc.perform(get("/students/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Student not found with id 99"))
                .andExpect(jsonPath("$.path").value("/students/99"));
    }

    @Test
    @DisplayName("POST /students with valid data returns 201")
    void create() throws Exception {
        when(studentService.addStudent(any(Student.class))).thenReturn(student(6, "Anil Reddy", "anil@example.com", 78));

        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"studentName":"Anil Reddy","department":"CSE","email":"anil@example.com","marks":78}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.studentId").value(6));
    }

    @Test
    @DisplayName("POST /students with invalid data returns 400 with every field error, and the service is not called")
    void create_invalid() throws Exception {
        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"studentName":"","department":"CSE","email":"not-an-email","marks":150}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.fieldErrors.studentName").value("Student name cannot be empty"))
                .andExpect(jsonPath("$.fieldErrors.email").value("Email must be valid"))
                .andExpect(jsonPath("$.fieldErrors.marks").value("Marks must be between 0 and 100"));

        verify(studentService, never()).addStudent(any());
    }

    @Test
    @DisplayName("POST /students with a used email returns 409")
    void create_duplicate() throws Exception {
        when(studentService.addStudent(any(Student.class))).thenThrow(new DuplicateStudentException("ravi@example.com"));

        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"studentName":"Copy","department":"IT","email":"ravi@example.com","marks":50}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("A student with email ravi@example.com already exists"));
    }

    @Test
    @DisplayName("PATCH /students/1/marks?value=120 returns 400 from InvalidMarksException")
    void patchMarks_invalid() throws Exception {
        when(studentService.updateMarks(1, 120)).thenThrow(new InvalidMarksException(120));

        mockMvc.perform(patch("/students/1/marks").param("value", "120"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid marks 120.0: marks must be between 0 and 100"));
    }

    @Test
    @DisplayName("GET /students/abc returns 400 for a non-number id")
    void getById_badId() throws Exception {
        mockMvc.perform(get("/students/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid value 'abc' for parameter 'id'"));
    }

    @Test
    @DisplayName("DELETE /students/1 returns 204")
    void deleteStudent() throws Exception {
        mockMvc.perform(delete("/students/1"))
                .andExpect(status().isNoContent());

        verify(studentService).deleteStudent(1);
    }

    @Test
    @DisplayName("DELETE /students/99 returns 404")
    void deleteStudent_notFound() throws Exception {
        doThrow(new StudentNotFoundException(99)).when(studentService).deleteStudent(99);

        mockMvc.perform(delete("/students/99"))
                .andExpect(status().isNotFound());
    }
}
