package com.wipro.placement.student.config;

import com.wipro.placement.student.entity.AppUser;
import com.wipro.placement.student.repository.AppUserRepository;
import com.wipro.placement.student.security.Role;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

// Makes sure the main admin account exists at every start-up.
// The password is NOT in the code: it is read from ADMIN_PASSWORD (environment variable or
// wipro-local.properties) only when the account is created. After that the admin changes it in Settings.
@Component
public class AdminAccountCreator implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminAccountCreator.class);

    private final AppUserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final MainAdmin mainAdmin;
    private final String password;

    public AdminAccountCreator(AppUserRepository repository, PasswordEncoder passwordEncoder, MainAdmin mainAdmin,
                               @Value("${app.admin.password:}") String password) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.mainAdmin = mainAdmin;
        this.password = password;
    }

    @Override
    public void run(String... args) {
        var existing = repository.findByEmailIgnoreCase(mainAdmin.email());
        if (existing.isPresent()) {
            if (existing.get().getRole() != Role.ADMIN) {
                log.error("{} is registered as {}, not as ADMIN. Delete that account or set ADMIN_EMAIL "
                        + "to another address.", mainAdmin.email(), existing.get().getRole());
            }
            return;
        }
        if (password == null || password.isBlank()) {
            log.warn("The main admin account {} does not exist and ADMIN_PASSWORD is not set, so it was not "
                    + "created. Add ADMIN_PASSWORD=... to wipro-local.properties and restart.", mainAdmin.email());
            return;
        }
        repository.save(new AppUser(mainAdmin.email(), passwordEncoder.encode(password), Role.ADMIN, null));
        log.info("Created the main admin account {}", mainAdmin.email());
    }
}
