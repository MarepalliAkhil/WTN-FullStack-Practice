package com.wipro.placement.student.service;

import com.wipro.placement.student.dto.DemoLoginResult;
import com.wipro.placement.student.entity.AppUser;
import com.wipro.placement.student.entity.Student;
import com.wipro.placement.student.repository.AppUserRepository;
import com.wipro.placement.student.repository.StudentRepository;
import com.wipro.placement.student.security.Role;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DemoLoginServiceTest {

    private final StudentRepository students = mock(StudentRepository.class);
    private final AppUserRepository users = mock(AppUserRepository.class);
    private final PasswordEncoder encoder = mock(PasswordEncoder.class);

    @Test
    void withoutDemoPassword_nothingIsCreated() {
        DemoLoginService service = new DemoLoginService(students, users, encoder, " ");
        ResponseStatusException ex = assertThrows(ResponseStatusException.class, service::createLogins);
        assertTrue(ex.getReason().startsWith("Set DEMO_PASSWORD"));
    }

    @Test
    @SuppressWarnings("unchecked")
    void createsStudentAndRecruiterLogins_withOneHash() {
        Student a = new Student();
        a.setStudentId(1101);
        a.setEmail("Ravi.Kumar@example.com");
        when(students.demoStudentsWithoutLogin()).thenReturn(List.of(a));
        when(users.existsByEmailIgnoreCase(anyString())).thenReturn(false);
        when(users.existsByEmailIgnoreCase("faculty@example.com")).thenReturn(true);
        when(encoder.encode("Demo2027pass")).thenReturn("$2a$hash");

        DemoLoginResult r = new DemoLoginService(students, users, encoder, "Demo2027pass").createLogins();

        assertEquals(1, r.students());
        assertEquals(2, r.staff());
        verify(encoder, times(1)).encode("Demo2027pass");
        ArgumentCaptor<List<AppUser>> saved = ArgumentCaptor.forClass(List.class);
        verify(users).saveAll(saved.capture());
        AppUser student = saved.getValue().get(0);
        assertEquals("ravi.kumar@example.com", student.getEmail());
        assertEquals(Role.STUDENT, student.getRole());
        assertEquals(1101, student.getStudentId());
        assertEquals(Role.FACULTY, saved.getValue().get(1).getRole());
    }
}
