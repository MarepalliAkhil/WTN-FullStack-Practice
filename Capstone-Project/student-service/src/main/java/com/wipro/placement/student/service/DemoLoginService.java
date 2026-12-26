package com.wipro.placement.student.service;

import com.wipro.placement.student.dto.DemoLoginResult;
import com.wipro.placement.student.entity.AppUser;
import com.wipro.placement.student.entity.Student;
import com.wipro.placement.student.exception.Errors;
import com.wipro.placement.student.repository.AppUserRepository;
import com.wipro.placement.student.repository.StudentRepository;
import com.wipro.placement.student.security.Role;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

// Login accounts for the demo data (database/05-demo-data-large.sql), so the demo students and recruiters can sign in.
// The password is NOT in the code or in the SQL file: it is DEMO_PASSWORD from wipro-local.properties.
// Only @example.com accounts get one (they can never receive e-mail, so they are clearly demo accounts).
@Service
public class DemoLoginService {

    private static final Logger log = LoggerFactory.getLogger(DemoLoginService.class);
    static final List<String> DEMO_STAFF = List.of("recruiter@example.com", "placement.officer@example.com", "faculty@example.com");

    private final StudentRepository studentRepository;
    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String demoPassword;

    public DemoLoginService(StudentRepository studentRepository, AppUserRepository userRepository,
                            PasswordEncoder passwordEncoder, @Value("${app.demo.password:}") String demoPassword) {
        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.demoPassword = demoPassword == null ? "" : demoPassword;
    }

    public boolean configured() {
        return !demoPassword.isBlank();
    }

    // at start-up: demo data loaded before is ready to use
    @EventListener(ApplicationReadyEvent.class)
    public void atStartUp() {
        if (configured()) {
            DemoLoginResult r = createLogins();
            if (r.students() + r.staff() > 0) {
                log.info("Created {} demo student logins and {} demo recruiter logins", r.students(), r.staff());
            }
        }
    }

    @Transactional
    public DemoLoginResult createLogins() {
        if (!configured()) {
            throw Errors.badRequest("Set DEMO_PASSWORD=... in wipro-local.properties (at least 8 characters with a "
                    + "letter and a digit) and restart student-service");
        }
        // one hash for all demo accounts: they share the demo password anyway, and it keeps this fast
        String hash = passwordEncoder.encode(demoPassword);
        List<Student> students = studentRepository.demoStudentsWithoutLogin();
        List<AppUser> created = new ArrayList<>();
        for (Student s : students) {
            if (!userRepository.existsByEmailIgnoreCase(s.getEmail())) {
                created.add(new AppUser(s.getEmail().toLowerCase(), hash, Role.STUDENT, s.getStudentId()));
            }
        }
        int staff = 0;
        for (String email : DEMO_STAFF) {
            if (!userRepository.existsByEmailIgnoreCase(email)) {
                created.add(new AppUser(email, hash, Role.FACULTY, null));
                staff++;
            }
        }
        userRepository.saveAll(created);
        int studentLogins = created.size() - staff;
        List<String> examples = created.stream().map(AppUser::getEmail).limit(5).toList();
        String message = created.isEmpty()
                ? "Every demo student and recruiter already has a login."
                : "Created " + studentLogins + " demo student logins and " + staff + " demo recruiter logins. "
                + "They sign in with DEMO_PASSWORD. Recruiter: recruiter@example.com.";
        return new DemoLoginResult(studentLogins, staff, examples, message);
    }
}
