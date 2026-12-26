package com.wipro.placement.application;

import com.wipro.placement.application.security.AuthUser;
import com.wipro.placement.application.security.JwtService;
import com.wipro.placement.application.security.Role;

// Makes JWTs for the tests
public final class TestTokens {

    // a made-up key used only by the tests (the real key comes from JWT_SECRET)
    public static final String SECRET = "unit-test-only-signing-key-0123456789abcdef";

    private static final JwtService JWT = new JwtService(SECRET, 60);

    private TestTokens() {
    }

    public static String admin() {
        return "Bearer " + JWT.generate(new AuthUser("officer@university.edu", Role.ADMIN, null));
    }

    public static String faculty() {
        return "Bearer " + JWT.generate(new AuthUser("coordinator@university.edu", Role.FACULTY, null));
    }

    public static String student(int studentId) {
        return "Bearer " + JWT.generate(new AuthUser("student" + studentId + "@university.edu", Role.STUDENT, studentId));
    }
}
