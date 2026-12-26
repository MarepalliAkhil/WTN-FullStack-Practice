package com.wipro.placement.application.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;

// Creates and checks JSON Web Tokens (HMAC-SHA256).
// The secret is NOT in the code: it comes from JWT_SECRET (environment variable or
// C:\Users\<you>\wipro-local.properties). All services use the same secret, so a token
// issued by Student Service is accepted by Course Service and Marks Service too.
@Component
public class JwtService {

    private static final String ISSUER = "placement-system";

    private final SecretKey key;
    private final Duration validity;

    public JwtService(@Value("${app.jwt.secret:}") String secret,
                      @Value("${app.jwt.validity-minutes:60}") long validityMinutes) {
        if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException("JWT_SECRET is missing or shorter than 32 characters. "
                    + "Add JWT_SECRET=<a long random text> to wipro-local.properties in your home folder "
                    + "(or set it as an environment variable). Use the same value for every service.");
        }
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.validity = Duration.ofMinutes(validityMinutes);
    }

    public String generate(AuthUser user) {
        Instant now = Instant.now();
        var builder = Jwts.builder()
                .issuer(ISSUER)
                .subject(user.getEmail())
                .claim("role", user.getRole().name())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(validity)));
        if (user.getStudentId() != null) {
            builder.claim("studentId", user.getStudentId());
        }
        return builder.signWith(key, Jwts.SIG.HS256).compact();
    }

    // Throws JwtException if the token is expired, changed, or signed with another key
    public AuthUser parse(String token) {
        Claims claims = Jwts.parser().verifyWith(key).requireIssuer(ISSUER).build()
                .parseSignedClaims(token).getPayload();
        String role = claims.get("role", String.class);
        if (role == null) {
            throw new JwtException("Token has no role");
        }
        return new AuthUser(claims.getSubject(), Role.valueOf(role), claims.get("studentId", Integer.class));
    }

    public long validitySeconds() {
        return validity.toSeconds();
    }
}
