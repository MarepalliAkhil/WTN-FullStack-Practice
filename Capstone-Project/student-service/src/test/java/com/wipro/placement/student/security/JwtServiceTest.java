package com.wipro.placement.student.security;

import com.wipro.placement.student.TestTokens;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JwtServiceTest {

    private final JwtService jwt = new JwtService(TestTokens.SECRET, 60);

    @Test
    void generateThenParse_keepsEmailRoleAndStudentId() {
        AuthUser user = jwt.parse(jwt.generate(new AuthUser("ravi@university.edu", Role.STUDENT, 7)));

        assertEquals("ravi@university.edu", user.getEmail());
        assertEquals(Role.STUDENT, user.getRole());
        assertEquals(7, user.getStudentId());
    }

    @Test
    void staffToken_hasNoStudentId() {
        AuthUser user = jwt.parse(jwt.generate(new AuthUser("coordinator@university.edu", Role.FACULTY, null)));

        assertEquals(Role.FACULTY, user.getRole());
        assertNull(user.getStudentId());
    }

    @Test
    void changedToken_isRejected() {
        String[] parts = jwt.generate(new AuthUser("ravi@university.edu", Role.STUDENT, 7)).split("\\.");
        // try to turn the payload into an ADMIN token without the key: the signature no longer matches
        String forgedPayload = Base64.getUrlEncoder().withoutPadding().encodeToString(
                "{\"sub\":\"ravi@university.edu\",\"role\":\"ADMIN\",\"iss\":\"placement-system\"}".getBytes());

        assertThrows(JwtException.class, () -> jwt.parse(parts[0] + "." + forgedPayload + "." + parts[2]));
    }

    @Test
    void tokenSignedWithAnotherKey_isRejected() {
        String token = new JwtService("a-completely-different-key-0123456789abcdef", 60)
                .generate(new AuthUser("x@university.edu", Role.ADMIN, null));

        assertThrows(JwtException.class, () -> jwt.parse(token));
    }

    @Test
    void expiredToken_isRejected() {
        String token = new JwtService(TestTokens.SECRET, -1).generate(new AuthUser("x@university.edu", Role.STUDENT, 7));

        assertThrows(JwtException.class, () -> jwt.parse(token));
    }

    @Test
    void missingOrShortSecret_stopsStartup() {
        assertThrows(IllegalStateException.class, () -> new JwtService("", 60));
        assertThrows(IllegalStateException.class, () -> new JwtService("too-short", 60));
    }
}
