package com.wipro.placement.student.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Locale;

// The main admin account (ADMIN_EMAIL, by default akhimarepalli666@gmail.com).
// It always exists, keeps the ADMIN role and can never be deleted. Every e-mail is sent from its address.
@Component
public class MainAdmin {

    private final String email;

    public MainAdmin(@Value("${app.admin.email}") String email) {
        this.email = email.trim().toLowerCase(Locale.ROOT);
    }

    public String email() {
        return email;
    }

    public boolean is(String otherEmail) {
        return otherEmail != null && email.equalsIgnoreCase(otherEmail.trim());
    }
}
