package com.wipro.placement.student.controller;

import com.wipro.placement.student.TestTokens;
import com.wipro.placement.student.entity.Branch;
import com.wipro.placement.student.entity.Student;
import com.wipro.placement.student.security.JwtService;
import com.wipro.placement.student.security.SecurityConfig;
import com.wipro.placement.student.service.EligibleDrivesService;
import com.wipro.placement.student.service.StudentService;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Authorized and unauthorized requests: the real SecurityConfig and JWT filter, with mocked services
@WebMvcTest(controllers = StudentController.class,
        properties = {"eureka.client.enabled=false", "spring.cloud.discovery.enabled=false",
                "app.jwt.secret=" + TestTokens.SECRET})
@Import({SecurityConfig.class, JwtService.class})
class StudentControllerSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StudentService service;

    @MockitoBean
    private EligibleDrivesService eligibleDrivesService;

    private Student student(int id) {
        Student s = new Student();
        s.setStudentId(id);
        s.setFullName("Student " + id);
        s.setBranch(Branch.CSE);
        return s;
    }

    @Test
    void noToken_401() throws Exception {
        mockMvc.perform(get("/students"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Login required: send a valid JWT"));
    }

    @Test
    void invalidToken_401() throws Exception {
        mockMvc.perform(get("/students").header("Authorization", "Bearer not.a.real.token"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void faculty_canListStudents() throws Exception {
        when(service.search(null, null)).thenReturn(List.of(student(1)));
        mockMvc.perform(get("/students").header("Authorization", TestTokens.faculty()))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].fullName").value("Student 1"));
    }

    @Test
    void student_cannotListStudents_403() throws Exception {
        mockMvc.perform(get("/students").header("Authorization", TestTokens.student(5)))
                .andExpect(status().isForbidden());
        verify(service, never()).search(any(), any());
    }

    @Test
    void student_ownProfile_200_otherProfile_403() throws Exception {
        when(service.getById(5)).thenReturn(student(5));
        mockMvc.perform(get("/students/5").header("Authorization", TestTokens.student(5))).andExpect(status().isOk());
        mockMvc.perform(get("/students/1").header("Authorization", TestTokens.student(5))).andExpect(status().isForbidden());
        verify(service, never()).getById(1);
    }

    @Test
    void student_cannotSeeStats_403() throws Exception {
        mockMvc.perform(get("/students/stats").header("Authorization", TestTokens.student(5)))
                .andExpect(status().isForbidden());
        verify(service, never()).stats();
    }

    @Test
    void tokenInHttpOnlyCookie_isAccepted() throws Exception {
        when(service.getById(5)).thenReturn(student(5));
        String token = TestTokens.student(5).substring(7);
        mockMvc.perform(get("/students/me").cookie(new Cookie("access_token", token))).andExpect(status().isOk());
    }

    @Test
    void staffCannotUseStudentOnlyEndpoint_403() throws Exception {
        mockMvc.perform(get("/students/me").header("Authorization", TestTokens.admin())).andExpect(status().isForbidden());
    }

    @Test
    void student_cannotVerify_403_faculty_can_200() throws Exception {
        String body = "{\"status\":\"VERIFIED\",\"remarks\":\"ok\"}";
        mockMvc.perform(put("/students/1/verification").header("Authorization", TestTokens.student(1))
                .contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isForbidden());
        when(service.verify(anyInt(), any())).thenReturn(student(1));
        mockMvc.perform(put("/students/1/verification").header("Authorization", TestTokens.faculty())
                .contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isOk());
    }

    @Test
    void rejectWithoutRemarks_400() throws Exception {
        mockMvc.perform(put("/students/1/verification").header("Authorization", TestTokens.faculty())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"REJECTED\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.remarksGiven").value("Remarks are required when a profile is rejected"));
    }

    @Test
    void faculty_cannotDelete_403_admin_can_204() throws Exception {
        mockMvc.perform(delete("/students/1").header("Authorization", TestTokens.faculty())).andExpect(status().isForbidden());
        verify(service, never()).delete(1);
        mockMvc.perform(delete("/students/1").header("Authorization", TestTokens.admin())).andExpect(status().isNoContent());
        verify(service).delete(1);
    }
}
