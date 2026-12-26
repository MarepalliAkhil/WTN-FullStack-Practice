package com.wipro.placement.application.security;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;

import java.io.IOException;

// JSON answers for 401 (not logged in) and 403 (logged in, but the role is not allowed)
public final class SecurityErrors {

    private SecurityErrors() {
    }

    public static AuthenticationEntryPoint unauthorized() {
        return (request, response, ex) -> write(response, 401, "Login required: send a valid JWT");
    }

    public static AccessDeniedHandler forbidden() {
        return (request, response, ex) -> write(response, 403, "Your role is not allowed to do this");
    }

    private static void write(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write("{\"status\":" + status + ",\"message\":\"" + message + "\"}");
    }
}
