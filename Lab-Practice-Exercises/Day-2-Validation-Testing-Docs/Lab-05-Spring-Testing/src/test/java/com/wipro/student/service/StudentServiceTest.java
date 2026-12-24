package com.wipro.student.service;

import com.wipro.student.entity.Student;
import com.wipro.student.exception.DuplicateStudentException;
import com.wipro.student.exception.InvalidMarksException;
import com.wipro.student.exception.StudentNotFoundException;
import com.wipro.student.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Exercises 1, 2 and 3: unit tests of StudentService.
// The repository is a Mockito MOCK, so no database is needed and each test controls what it returns.
@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;   // fake repository

    @InjectMocks
    private StudentService studentService;         // real service, with the mock injected

    private Student ravi;

    @BeforeEach
    void setUp() {
        ravi = new Student("Ravi Kumar", "CSE", "ravi@example.com", 85.0);
        ravi.setStudentId(1);
    }

    // ---------- 1. Student creation ----------

    @Test
    @DisplayName("addStudent saves a new student and returns it with an id")
    void addStudent_savesNewStudent() {
        Student input = new Student("Anil Reddy", "IT", "anil@example.com", 78.0);
        Student saved = new Student("Anil Reddy", "IT", "anil@example.com", 78.0);
        saved.setStudentId(6);
        when(studentRepository.existsByEmailIgnoreCase("anil@example.com")).thenReturn(false);
        when(studentRepository.save(input)).thenReturn(saved);

        Student result = studentService.addStudent(input);

        assertEquals(6, result.getStudentId());
        assertEquals("Anil Reddy", result.getStudentName());
        verify(studentRepository, times(1)).save(input);
    }

    @Test
    @DisplayName("addStudent throws DuplicateStudentException when the email is used")
    void addStudent_duplicateEmail_throws() {
        when(studentRepository.existsByEmailIgnoreCase("ravi@example.com")).thenReturn(true);

        DuplicateStudentException ex = assertThrows(DuplicateStudentException.class,
                () -> studentService.addStudent(new Student("Copy", "IT", "ravi@example.com", 50.0)));

        assertEquals("A student with email ravi@example.com already exists", ex.getMessage());
        verify(studentRepository, never()).save(any());
    }

    // ---------- 2. Student retrieval ----------

    @Test
    @DisplayName("getStudentById returns the student when it exists")
    void getStudentById_found() {
        when(studentRepository.findById(1)).thenReturn(Optional.of(ravi));

        Student result = studentService.getStudentById(1);

        assertSame(ravi, result);
        verify(studentRepository).findById(1);
    }

    @Test
    @DisplayName("getAllStudents returns every student from the repository")
    void getAllStudents_returnsList() {
        Student priya = new Student("Priya Sharma", "ECE", "priya@example.com", 91.5);
        when(studentRepository.findAll()).thenReturn(List.of(ravi, priya));

        List<Student> result = studentService.getAllStudents();

        assertEquals(2, result.size());
        assertEquals("Priya Sharma", result.get(1).getStudentName());
    }

    // ---------- 3. Student not found ----------

    @Test
    @DisplayName("getStudentById throws StudentNotFoundException for an unknown id")
    void getStudentById_notFound_throws() {
        when(studentRepository.findById(99)).thenReturn(Optional.empty());

        StudentNotFoundException ex = assertThrows(StudentNotFoundException.class,
                () -> studentService.getStudentById(99));

        assertEquals("Student not found with id 99", ex.getMessage());
    }

    @Test
    @DisplayName("updateStudent throws StudentNotFoundException and saves nothing")
    void updateStudent_notFound_throws() {
        when(studentRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(StudentNotFoundException.class,
                () -> studentService.updateStudent(99, new Student("X", "CSE", "x@example.com", 50.0)));

        verify(studentRepository, never()).save(any());
    }

    // ---------- 4. Student deletion ----------

    @Test
    @DisplayName("deleteStudent deletes an existing student")
    void deleteStudent_deletes() {
        when(studentRepository.findById(1)).thenReturn(Optional.of(ravi));

        studentService.deleteStudent(1);

        verify(studentRepository, times(1)).deleteById(1);
    }

    @Test
    @DisplayName("deleteStudent of an unknown id throws and never calls deleteById")
    void deleteStudent_notFound_doesNotDelete() {
        when(studentRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(StudentNotFoundException.class, () -> studentService.deleteStudent(99));

        verify(studentRepository, never()).deleteById(anyInt());
    }

    // ---------- extra: invalid marks ----------

    @Test
    @DisplayName("updateMarks rejects 120 with InvalidMarksException before touching the database")
    void updateMarks_invalid_throws() {
        assertThrows(InvalidMarksException.class, () -> studentService.updateMarks(1, 120));

        verify(studentRepository, never()).findById(anyInt());
        verify(studentRepository, never()).save(any());
    }

    @Test
    @DisplayName("updateMarks saves valid marks")
    void updateMarks_valid_saves() {
        when(studentRepository.findById(1)).thenReturn(Optional.of(ravi));
        when(studentRepository.save(ravi)).thenReturn(ravi);

        Student result = studentService.updateMarks(1, 95);

        assertEquals(95.0, result.getMarks());
        verify(studentRepository).save(ravi);
    }
}
