package com.wipro.placement.student.service;

import com.wipro.placement.student.dto.CreateUserRequest;
import com.wipro.placement.student.dto.LoginRequest;
import com.wipro.placement.student.TestProfiles;
import com.wipro.placement.student.dto.ChangePasswordRequest;
import com.wipro.placement.student.dto.RegisterRequest;
import com.wipro.placement.student.dto.UserView;
import com.wipro.placement.student.config.MainAdmin;
import com.wipro.placement.student.mail.MailService;
import com.wipro.placement.student.mail.MailTemplates;
import org.mockito.ArgumentCaptor;

import com.wipro.placement.student.entity.AppUser;
import com.wipro.placement.student.entity.Branch;
import com.wipro.placement.student.entity.Student;
import com.wipro.placement.student.entity.VerificationStatus;
import com.wipro.placement.student.repository.AppUserRepository;
import com.wipro.placement.student.repository.StudentRepository;
import com.wipro.placement.student.security.AuthUser;
import com.wipro.placement.student.security.Role;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    private static final String HASH = "$2a$10$hashValueUsedOnlyInThisTest";

    @Mock
    private AppUserRepository userRepository;

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private StudentService studentService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private MainAdmin mainAdmin;

    @Mock
    private MailService mailService;

    @InjectMocks
    private AuthService authService;

    private RegisterRequest registration(String email, String roll) {
        return TestProfiles.registration(email, roll);
    }

    @Test
    void login_correctPassword_returnsRole() {
        when(userRepository.findByEmailIgnoreCase("ravi@university.edu"))
                .thenReturn(Optional.of(new AppUser("ravi@university.edu", HASH, Role.STUDENT, 1)));
        when(passwordEncoder.matches("Secret123", HASH)).thenReturn(true);

        when(mailService.signInAlerts()).thenReturn(true);
        Student ravi = new Student();
        ravi.setFullName("Ravi Kumar");
        when(studentRepository.findById(1)).thenReturn(Optional.of(ravi));
        ArgumentCaptor<MailTemplates.Mail> mail = ArgumentCaptor.forClass(MailTemplates.Mail.class);

        AuthUser user = authService.login(new LoginRequest("ravi@university.edu", "Secret123"));

        assertEquals(Role.STUDENT, user.getRole());
        assertEquals(1, user.getStudentId());
        // the sign-in alert e-mail
        verify(mailService).send(eq("ravi@university.edu"), mail.capture());
        assertEquals("New sign-in to your placement portal account", mail.getValue().subject());
        assertTrue(mail.getValue().text().contains("Dear Ravi Kumar"));
    }

    @Test
    void register_tellsEveryRecruiterAndAdmin_byEmail() {
        when(studentService.register(any(Student.class))).thenAnswer(i -> {
            Student s = i.getArgument(0);
            s.setStudentId(8);
            return s;
        });
        when(passwordEncoder.encode("Secret123")).thenReturn(HASH);
        when(userRepository.save(any(AppUser.class))).thenAnswer(i -> i.getArgument(0));
        when(userRepository.findByRoleInOrderByEmailAsc(any())).thenReturn(List.of(
                new AppUser("recruiter@gmail.com", HASH, Role.FACULTY, null),
                new AppUser("akhimarepalli666@gmail.com", HASH, Role.ADMIN, null)));
        ArgumentCaptor<MailTemplates.Mail> mail = ArgumentCaptor.forClass(MailTemplates.Mail.class);

        authService.register(registration("ravi@gmail.com", "2300032442"));

        verify(mailService).send(eq("recruiter@gmail.com"), mail.capture());
        verify(mailService).send(eq("akhimarepalli666@gmail.com"), any(MailTemplates.Mail.class));
        assertTrue(mail.getValue().subject().startsWith("New registration: "));
        assertTrue(mail.getValue().text().contains("waiting for verification"));
    }

    @Test
    void changePassword_sendsASecurityEmail() {
        AppUser user = new AppUser("faculty@university.edu", HASH, Role.FACULTY, null);
        when(userRepository.findByEmailIgnoreCase("faculty@university.edu")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("Old12345", HASH)).thenReturn(true);
        when(passwordEncoder.encode("New12345")).thenReturn("$2a$new");
        ArgumentCaptor<MailTemplates.Mail> mail = ArgumentCaptor.forClass(MailTemplates.Mail.class);

        authService.changePassword(new AuthUser("faculty@university.edu", Role.FACULTY, null),
                new ChangePasswordRequest("Old12345", "New12345"));

        verify(mailService).send(eq("faculty@university.edu"), mail.capture());
        assertEquals("Your password was changed", mail.getValue().subject());
    }

    @Test
    void wrongPassword_and_unknownEmail_giveTheSame401() {
        when(userRepository.findByEmailIgnoreCase("ravi@university.edu"))
                .thenReturn(Optional.of(new AppUser("ravi@university.edu", HASH, Role.STUDENT, 1)));
        when(passwordEncoder.matches("wrong123", HASH)).thenReturn(false);
        when(userRepository.findByEmailIgnoreCase("nobody@university.edu")).thenReturn(Optional.empty());

        ResponseStatusException wrong = assertThrows(ResponseStatusException.class,
                () -> authService.login(new LoginRequest("ravi@university.edu", "wrong123")));
        ResponseStatusException unknown = assertThrows(ResponseStatusException.class,
                () -> authService.login(new LoginRequest("nobody@university.edu", "wrong123")));

        assertEquals(401, wrong.getStatusCode().value());
        assertEquals(wrong.getReason(), unknown.getReason()); // does not reveal which e-mails exist
    }

    @Test
    void register_createsPendingProfileAndStudentLogin_withHashedPassword() {
        when(studentService.register(any(Student.class))).thenAnswer(i -> {
            Student s = i.getArgument(0);
            s.setStudentId(8);
            return s;
        });
        when(passwordEncoder.encode("Secret123")).thenReturn(HASH);
        when(userRepository.save(any(AppUser.class))).thenAnswer(i -> i.getArgument(0));

        UserView view = authService.register(registration("Ravi@University.edu", "2300032442"));

        ArgumentCaptor<Student> student = ArgumentCaptor.forClass(Student.class);
        verify(studentService).register(student.capture());
        assertEquals("ravi@university.edu", student.getValue().getEmail());
        assertEquals(VerificationStatus.PENDING, student.getValue().getVerificationStatus());
        ArgumentCaptor<AppUser> user = ArgumentCaptor.forClass(AppUser.class);
        verify(userRepository).save(user.capture());
        assertEquals(HASH, user.getValue().getPasswordHash());
        assertEquals(Role.STUDENT, view.role());
        assertEquals(8, view.studentId());
    }

    @Test
    void register_emailTaken_409_andNothingSaved() {
        when(userRepository.existsByEmailIgnoreCase("ravi@university.edu")).thenReturn(true);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> authService.register(registration("ravi@university.edu", "2300032442")));

        assertEquals(409, ex.getStatusCode().value());
        verify(studentService, never()).register(any());
    }

    @Test
    void register_rollNumberTaken_409() {
        when(studentRepository.existsByRollNumberIgnoreCase("2300032442")).thenReturn(true);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> authService.register(registration("new@university.edu", "2300032442")));

        assertEquals("Roll number 2300032442 is already registered", ex.getReason());
    }

    @Test
    void createStaffUser_studentRole_rejected() {
        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> authService.createStaffUser(
                new CreateUserRequest("x@university.edu", "Secret123", Role.STUDENT)));

        assertEquals(400, ex.getStatusCode().value());
        verify(userRepository, never()).save(any());
    }

    @Test
    void deleteOwnAccount_rejected() {
        when(userRepository.findById(1)).thenReturn(Optional.of(new AppUser("admin@university.edu", HASH, Role.ADMIN, null)));

        assertThrows(ResponseStatusException.class,
                () -> authService.deleteUser(1, new AuthUser("admin@university.edu", Role.ADMIN, null)));
        verify(userRepository, never()).delete(any());
    }

    @Test
    void mainAdmin_canNeverBeDeleted() {
        when(userRepository.findById(1)).thenReturn(Optional.of(
                new AppUser("akhimarepalli666@gmail.com", HASH, Role.ADMIN, null)));
        when(mainAdmin.is("akhimarepalli666@gmail.com")).thenReturn(true);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> authService.deleteUser(1, new AuthUser("second.admin@example.com", Role.ADMIN, null)));
        assertEquals("The main admin account akhimarepalli666@gmail.com cannot be deleted", ex.getReason());
        verify(userRepository, never()).delete(any());
    }

    @Test
    void createStaffUser_emailsTheNewRecruiter_withoutThePassword() {
        when(passwordEncoder.encode("Secret123")).thenReturn(HASH);
        when(userRepository.save(any(AppUser.class))).thenAnswer(i -> i.getArgument(0));
        ArgumentCaptor<MailTemplates.Mail> mail = ArgumentCaptor.forClass(MailTemplates.Mail.class);

        UserView view = authService.createStaffUser(new CreateUserRequest("Recruiter@Example.com", "Secret123", Role.FACULTY));

        assertEquals("recruiter@example.com", view.email());
        verify(mailService).send(eq("recruiter@example.com"), mail.capture());
        assertTrue(mail.getValue().text().contains("faculty / recruiter account"));
        assertFalse(mail.getValue().text().contains("Secret123"));
    }

    @Test
    void changePassword_needsTheCurrentPassword() {
        AppUser user = new AppUser("faculty@university.edu", HASH, Role.FACULTY, null);
        when(userRepository.findByEmailIgnoreCase("faculty@university.edu")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("Wrong1234", HASH)).thenReturn(false);
        AuthUser current = new AuthUser("faculty@university.edu", Role.FACULTY, null);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> authService.changePassword(current, new ChangePasswordRequest("Wrong1234", "NewSecret9")));
        assertEquals("The current password is wrong", ex.getReason());

        when(passwordEncoder.matches("Secret123", HASH)).thenReturn(true);
        when(passwordEncoder.encode("NewSecret9")).thenReturn("$2a$10$newHash");
        authService.changePassword(current, new ChangePasswordRequest("Secret123", "NewSecret9"));
        assertEquals("$2a$10$newHash", user.getPasswordHash());
        verify(userRepository).save(user);
    }
}
