package com.wipro.studentservice.controller;

import com.wipro.studentservice.entity.Student;
import com.wipro.studentservice.exception.NotFoundException;
import com.wipro.studentservice.service.StudentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// MockMvc tests of the REST layer; no database, no Eureka, no Kafka needed
@WebMvcTest(controllers = StudentController.class,
        properties = {"eureka.client.enabled=false", "spring.cloud.discovery.enabled=false"})
class StudentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StudentService service;

    @Test
    void getAll_returns200() throws Exception {
        Student s = new Student("Ravi Kumar", "ravi@example.com", "CSE");
        s.setStudentId(1);
        when(service.getAll()).thenReturn(List.of(s));

        mockMvc.perform(get("/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].studentName").value("Ravi Kumar"));
    }

    @Test
    void getById_missing_returns404() throws Exception {
        when(service.getById(99)).thenThrow(new NotFoundException(99));

        mockMvc.perform(get("/students/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Student not found with id 99"));
    }

    @Test
    void post_valid_returns201() throws Exception {
        Student saved = new Student("Anil Reddy", "anil@example.com", "IT");
        saved.setStudentId(4);
        when(service.add(any(Student.class))).thenReturn(saved);

        mockMvc.perform(post("/students").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentName\":\"Anil Reddy\",\"email\":\"anil@example.com\",\"department\":\"IT\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.studentId").value(4));
    }

    @Test
    void post_invalid_returns400_andServiceNotCalled() throws Exception {
        mockMvc.perform(post("/students").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentName\":\"\",\"email\":\"bad\",\"department\":\"IT\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.studentName").value("Student name cannot be empty"))
                .andExpect(jsonPath("$.fieldErrors.email").value("Email must be valid"));

        verify(service, never()).add(any());
    }
}
