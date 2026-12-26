package com.wipro.courseservice.service;

import com.wipro.courseservice.entity.Course;
import com.wipro.courseservice.exception.NotFoundException;
import com.wipro.courseservice.repository.CourseRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CourseServiceTest {

    @Mock
    private CourseRepository repository;

    @InjectMocks
    private CourseService service;

    @Test
    void add_clearsIdAndSaves() {
        Course course = new Course("React", 3, "IT");
        course.setCourseId(77); // a client must not choose the id
        when(repository.save(course)).thenReturn(course);

        service.add(course);

        assertNull(course.getCourseId());
        verify(repository).save(course);
    }

    @Test
    void findByDepartment_delegates() {
        when(repository.findByDepartment("CSE")).thenReturn(List.of(new Course("Java", 4, "CSE")));

        assertEquals(1, service.findByDepartment("CSE").size());
    }

    @Test
    void update_missing_throwsAndDoesNotSave() {
        when(repository.findById(99)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.update(99, new Course("X", 3, "IT")));

        verify(repository, never()).save(any());
    }
}
