package com.wipro.placement.student.controller;

import com.wipro.placement.student.TestTokens;
import com.wipro.placement.student.dto.LoginRequest;
import com.wipro.placement.student.dto.MeResponse;
import com.wipro.placement.student.security.AuthUser;
import com.wipro.placement.student.security.JwtService;
import com.wipro.placement.student.security.Role;
import com.wipro.placement.student.security.SecurityConfig;
import com.wipro.placement.student.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = AuthController.class,
        properties = {"eureka.client.enabled=false", "spring.cloud.discovery.enabled=false",
                "app.jwt.secret=" + TestTokens.SECRET})
@Import({SecurityConfig.class, JwtService.class})
class AuthControllerTest {

    private static final String LOGIN = "{\"email\":\"ravi@university.edu\",\"password\":\"Secret123\"}";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService authService;

    @Test
    void login_setsHttpOnlyStrictCookie_andBodyHasNoToken() throws Exception {
        AuthUser user = new AuthUser("ravi@university.edu", Role.STUDENT, 1);
        when(authService.login(any(LoginRequest.class))).thenReturn(user);
        when(authService.me(any(AuthUser.class))).thenReturn(new MeResponse("ravi@university.edu", Role.STUDENT, 1, "Ravi Kumar"));

        mockMvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON).content(LOGIN))
                .andExpect(status().isOk())
                .andExpect(header().string("Set-Cookie", allOf(containsString("access_token="),
                        containsString("HttpOnly"), containsString("SameSite=Strict"), containsString("Path=/"))))
                .andExpect(jsonPath("$.role").value("STUDENT"))
                .andExpect(jsonPath("$.displayName").value("Ravi Kumar"))
                .andExpect(jsonPath("$.token").doesNotExist());
    }

    @Test
    void token_returnsBearerTokenForApiTools() throws Exception {
        AuthUser user = new AuthUser("admin@university.edu", Role.ADMIN, null);
        when(authService.login(any(LoginRequest.class))).thenReturn(user);
        when(authService.me(any(AuthUser.class))).thenReturn(new MeResponse("admin@university.edu", Role.ADMIN, null, "admin@university.edu"));

        mockMvc.perform(post("/auth/token").contentType(MediaType.APPLICATION_JSON).content(LOGIN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.token").isString())
                .andExpect(jsonPath("$.user.role").value("ADMIN"));
    }

    @Test
    void wrongPassword_401() throws Exception {
        when(authService.login(any(LoginRequest.class)))
                .thenThrow(new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));

        mockMvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON).content(LOGIN))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid email or password"));
    }

    @Test
    void register_invalidForm_400_withAllFieldErrors() throws Exception {
        String body = """
                {"rollNumber":"12","fullName":"R","phone":"12345","branch":"CSE","graduationYear":2027,
                 "cgpa":11,"backlogs":0,"email":"ravi@","password":"short"}""";
        mockMvc.perform(post("/auth/register").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.rollNumber").value("Roll number must be 5-15 letters or digits"))
                .andExpect(jsonPath("$.fieldErrors.fullName").value("Full name must be 2-60 letters, spaces or dots"))
                .andExpect(jsonPath("$.fieldErrors.phone").value("Phone number must be a 10-digit mobile number"))
                .andExpect(jsonPath("$.fieldErrors.cgpa").value("CGPA must be between 0 and 10"))
                .andExpect(jsonPath("$.fieldErrors.email").value("Email must be valid"))
                .andExpect(jsonPath("$.fieldErrors.password")
                        .value("Password must be 8-64 characters with at least one letter and one digit"));
        verify(authService, never()).register(any());
    }

    @Test
    void logout_expiresTheCookie() throws Exception {
        mockMvc.perform(post("/auth/logout"))
                .andExpect(status().isNoContent())
                .andExpect(header().string("Set-Cookie", containsString("Max-Age=0")));
    }

    @Test
    void me_withoutToken_401_withToken_200() throws Exception {
        mockMvc.perform(get("/auth/me")).andExpect(status().isUnauthorized());
        when(authService.me(any(AuthUser.class)))
                .thenReturn(new MeResponse("coordinator@university.edu", Role.FACULTY, null, "coordinator@university.edu"));
        mockMvc.perform(get("/auth/me").header("Authorization", TestTokens.faculty()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("FACULTY"));
    }
}
