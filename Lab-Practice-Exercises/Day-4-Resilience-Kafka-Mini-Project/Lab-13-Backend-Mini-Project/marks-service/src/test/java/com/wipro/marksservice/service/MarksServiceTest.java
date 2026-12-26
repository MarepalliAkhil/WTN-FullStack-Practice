package com.wipro.marksservice.service;

import com.wipro.marksservice.client.CourseClient;
import com.wipro.marksservice.client.CourseDto;
import com.wipro.marksservice.client.StudentClient;
import com.wipro.marksservice.client.StudentDto;
import com.wipro.marksservice.dto.ReportCard;
import com.wipro.marksservice.entity.Marks;
import com.wipro.marksservice.exception.BadReferenceException;
import com.wipro.marksservice.repository.MarksRepository;
import com.wipro.marksservice.repository.MarksSheetRepository;
import feign.FeignException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// The Feign clients are mocked, so these tests need neither Student Service nor Course Service
@ExtendWith(MockitoExtension.class)
class MarksServiceTest {

    @Mock
    private MarksRepository repository;

    @Mock
    private StudentClient studentClient;

    @Mock
    private CourseClient courseClient;

    @Mock
    private MarksSheetRepository marksSheetRepository;

    @InjectMocks
    private MarksService service;

    @Test
    void add_checksStudentAndCourse_thenSaves() {
        Marks marks = new Marks(1, 1, 85.0);
        when(studentClient.getStudent(1)).thenReturn(new StudentDto(1, "Ravi Kumar", "ravi@example.com", "CSE"));
        when(courseClient.getCourse(1)).thenReturn(new CourseDto(1, "Java", 4, "CSE"));
        when(repository.save(marks)).thenReturn(marks);

        service.add(marks);

        verify(repository).save(marks);
    }

    @Test
    void add_unknownStudent_badReference_andNotSaved() {
        when(studentClient.getStudent(99)).thenThrow(mock(FeignException.NotFound.class));

        BadReferenceException ex = assertThrows(BadReferenceException.class, () -> service.add(new Marks(99, 1, 50.0)));

        assertEquals("Student 99 does not exist in Student Service", ex.getMessage());
        verify(repository, never()).save(any());
    }

    @Test
    void reportCard_combinesThreeSources() {
        when(studentClient.getStudent(1)).thenReturn(new StudentDto(1, "Ravi Kumar", "ravi@example.com", "CSE"));
        when(repository.findByStudentId(1)).thenReturn(List.of(new Marks(1, 1, 85.0), new Marks(1, 2, 78.0)));
        when(courseClient.getCourse(1)).thenReturn(new CourseDto(1, "Java", 4, "CSE"));
        when(courseClient.getCourse(2)).thenReturn(new CourseDto(2, "DBMS", 3, "CSE"));

        ReportCard card = service.reportCard(1);

        assertEquals("Ravi Kumar", card.studentName());
        assertEquals(List.of("Java", "DBMS"), card.courses().stream().map(ReportCard.Line::courseName).toList());
        assertEquals(81.5, card.average());
        assertEquals("Pass", card.result());
    }

    @Test
    void reportCard_failWhenAnyScoreBelow40() {
        when(studentClient.getStudent(3)).thenReturn(new StudentDto(3, "Kiran Rao", "kiran@example.com", "CSE"));
        when(repository.findByStudentId(3)).thenReturn(List.of(new Marks(3, 1, 90.0), new Marks(3, 2, 35.0)));
        when(courseClient.getCourse(1)).thenReturn(new CourseDto(1, "Java", 4, "CSE"));
        when(courseClient.getCourse(2)).thenReturn(new CourseDto(2, "DBMS", 3, "CSE"));

        assertEquals("Fail", service.reportCard(3).result());
    }
}
