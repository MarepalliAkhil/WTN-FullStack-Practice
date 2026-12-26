package com.wipro.placement.student.service;

import com.wipro.placement.student.config.MainAdmin;
import com.wipro.placement.student.mail.MailService;
import com.wipro.placement.student.mail.MailTemplates;
import com.wipro.placement.student.dto.ChangePasswordRequest;
import com.wipro.placement.student.dto.CreateUserRequest;
import com.wipro.placement.student.dto.LoginRequest;
import com.wipro.placement.student.dto.MeResponse;
import com.wipro.placement.student.dto.RegisterRequest;
import com.wipro.placement.student.dto.UserView;
import com.wipro.placement.student.entity.AppUser;
import com.wipro.placement.student.entity.Student;
import com.wipro.placement.student.exception.Errors;
import com.wipro.placement.student.repository.AppUserRepository;
import com.wipro.placement.student.repository.StudentRepository;
import com.wipro.placement.student.security.AuthUser;
import com.wipro.placement.student.security.Role;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AuthService {

    // the same answer for "no such user" and "wrong password", so nobody can find out which e-mails exist
    static final String BAD_LOGIN = "Invalid email or password";

    private final AppUserRepository userRepository;
    private final StudentRepository studentRepository;
    private final StudentService studentService;
    private final PasswordEncoder passwordEncoder;
    private final MainAdmin mainAdmin;
    private final MailService mailService;

    public AuthService(AppUserRepository userRepository, StudentRepository studentRepository,
                       StudentService studentService, PasswordEncoder passwordEncoder, MainAdmin mainAdmin,
                       MailService mailService) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.studentService = studentService;
        this.passwordEncoder = passwordEncoder;
        this.mainAdmin = mainAdmin;
        this.mailService = mailService;
    }

    public AuthUser login(LoginRequest request) {
        AppUser user = userRepository.findByEmailIgnoreCase(request.email().trim())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, BAD_LOGIN));
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, BAD_LOGIN);
        }
        if (mailService.signInAlerts()) {
            mailService.send(user.getEmail(), MailTemplates.signIn(displayName(user), roleName(user.getRole()),
                    LocalDateTime.now(), mailService.portalUrl()));
        }
        return new AuthUser(user.getEmail(), user.getRole(), user.getStudentId());
    }

    public MeResponse me(AuthUser user) {
        String name = user.getEmail();
        if (user.getStudentId() != null) {
            name = studentRepository.findById(user.getStudentId()).map(Student::getFullName).orElse(name);
        }
        return new MeResponse(user.getEmail(), user.getRole(), user.getStudentId(), name);
    }

    // One transaction: the profile and the login are saved together, or neither is.
    // The Kafka event "student-registered" is sent only after the commit.
    @Transactional
    public UserView register(RegisterRequest r) {
        String email = r.email().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(email) || studentRepository.existsByEmailIgnoreCase(email)) {
            throw Errors.conflict("Email " + email + " is already registered");
        }
        if (studentRepository.existsByRollNumberIgnoreCase(r.rollNumber().trim())) {
            throw Errors.conflict("Roll number " + r.rollNumber().trim() + " is already registered");
        }
        Student s = new Student();
        s.setRollNumber(r.rollNumber().trim().toUpperCase());
        s.setEmail(email);
        StudentService.copyProfile(s, r);
        Student saved = studentService.register(s);
        AppUser user = userRepository.save(new AppUser(email, passwordEncoder.encode(r.password()),
                Role.STUDENT, saved.getStudentId()));
        // every FACULTY / RECRUITER and ADMIN hears about the new student to verify (after the commit)
        for (AppUser staff : userRepository.findByRoleInOrderByEmailAsc(List.of(Role.FACULTY, Role.ADMIN))) {
            mailService.send(staff.getEmail(), MailTemplates.newRegistration(staff.getEmail(), saved.getFullName(),
                    saved.getRollNumber(), saved.getBranch().name(), saved.getGraduationYear(), mailService.portalUrl()));
        }
        return view(user);
    }

    @Transactional
    public UserView createStaffUser(CreateUserRequest r) {
        if (r.role() == Role.STUDENT) {
            throw Errors.badRequest("Student accounts are created by student registration");
        }
        String email = r.email().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw Errors.conflict("Email " + email + " is already registered");
        }
        AppUser saved = userRepository.save(new AppUser(email, passwordEncoder.encode(r.password()), r.role(), null));
        // tell the new faculty / recruiter (after the commit); the password is never e-mailed
        mailService.send(email, MailTemplates.staffAccount(email, r.role().name(), mailService.portalUrl()));
        return view(saved);
    }

    // Profile settings: the user must give the current password to set a new one
    @Transactional
    public void changePassword(AuthUser current, ChangePasswordRequest r) {
        AppUser user = userRepository.findByEmailIgnoreCase(current.getEmail())
                .orElseThrow(() -> Errors.notFound("User not found"));
        if (!passwordEncoder.matches(r.currentPassword(), user.getPasswordHash())) {
            throw Errors.badRequest("The current password is wrong");
        }
        user.setPasswordHash(passwordEncoder.encode(r.newPassword()));
        userRepository.save(user);
        mailService.send(user.getEmail(), MailTemplates.passwordChanged(displayName(user), LocalDateTime.now(),
                mailService.portalUrl()));
    }

    public List<UserView> allUsers() {
        return userRepository.findAllByOrderByRoleAscEmailAsc().stream().map(this::view).toList();
    }

    @Transactional
    public void deleteUser(int userId, AuthUser current) {
        AppUser user = userRepository.findById(userId)
                .orElseThrow(() -> Errors.notFound("User not found with id " + userId));
        if (mainAdmin.is(user.getEmail())) {
            throw Errors.badRequest("The main admin account " + user.getEmail() + " cannot be deleted");
        }
        if (user.getEmail().equalsIgnoreCase(current.getEmail())) {
            throw Errors.badRequest("You cannot delete your own account");
        }
        if (user.getStudentId() != null) {
            throw Errors.badRequest("This is a student's login: delete the student instead");
        }
        userRepository.delete(user);
    }

    private String displayName(AppUser user) {
        if (user.getStudentId() != null) {
            return studentRepository.findById(user.getStudentId()).map(Student::getFullName).orElse(user.getEmail());
        }
        return user.getEmail();
    }

    private static String roleName(Role role) {
        return switch (role) {
            case STUDENT -> "a student";
            case FACULTY -> "a faculty / recruiter";
            case ADMIN -> "an admin";
        };
    }

    private UserView view(AppUser user) {
        return UserView.of(user, mainAdmin.is(user.getEmail()));
    }
}
