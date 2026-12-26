package com.wipro.studentservice.service;

import com.wipro.studentservice.dto.StudentCourses;
import com.wipro.studentservice.entity.Student;
import com.wipro.studentservice.event.StudentEventProducer;
import com.wipro.studentservice.exception.NotFoundException;
import com.wipro.studentservice.repository.StudentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Unit tests: repository, course lookup and Kafka producer are Mockito mocks
@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository repository;

    @Mock
    private CourseLookupService courseLookupService;

    @Mock
    private StudentEventProducer eventProducer;

    @InjectMocks
    private StudentService service;

    private Student student(int id, String name) {
        Student s = new Student(name, name.toLowerCase().replace(' ', '.') + "@example.com", "CSE");
        s.setStudentId(id);
        return s;
    }

    @Test
    void add_savesStudentAndPublishesEvent() {
        Student input = new Student("Anil Reddy", "anil@example.com", "IT");
        Student saved = student(4, "Anil Reddy");
        when(repository.existsByEmailIgnoreCase("anil@example.com")).thenReturn(false);
        when(repository.save(input)).thenReturn(saved);

        Student result = service.add(input);

        assertEquals(4, result.getStudentId());
        verify(eventProducer).studentRegistered(saved); // Kafka event sent for the saved student
    }

    @Test
    void add_duplicateEmail_conflictAndNoEvent() {
        when(repository.existsByEmailIgnoreCase("ravi@example.com")).thenReturn(true);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.add(new Student("Copy", "ravi@example.com", "IT")));

        assertEquals(409, ex.getStatusCode().value());
        verify(repository, never()).save(any());
        verify(eventProducer, never()).studentRegistered(any());
    }

    @Test
    void getById_found() {
        when(repository.findById(1)).thenReturn(Optional.of(student(1, "Ravi Kumar")));

        assertEquals("Ravi Kumar", service.getById(1).getStudentName());
    }

    @Test
    void getById_notFound_throws() {
        when(repository.findById(99)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(NotFoundException.class, () -> service.getById(99));

        assertEquals("Student not found with id 99", ex.getMessage());
    }

    @Test
    void delete_existing_deletes() {
        when(repository.findById(1)).thenReturn(Optional.of(student(1, "Ravi Kumar")));

        service.delete(1);

        verify(repository).deleteById(1);
    }

    @Test
    void delete_missing_doesNotDelete() {
        when(repository.findById(99)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.delete(99));

        verify(repository, never()).deleteById(any());
    }

    @Test
    void getCoursesOfStudent_usesCourseLookup() {
        Student ravi = student(1, "Ravi Kumar");
        StudentCourses answer = new StudentCourses(1, "Ravi Kumar", "CSE", List.of(), true, "fallback");
        when(repository.findById(1)).thenReturn(Optional.of(ravi));
        when(courseLookupService.coursesFor(ravi)).thenReturn(answer);

        assertEquals(answer, service.getCoursesOfStudent(1));
    }
}
