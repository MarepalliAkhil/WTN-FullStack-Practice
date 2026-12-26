package com.wipro.placement.student.controller;

import com.wipro.placement.student.TestTokens;
import com.wipro.placement.student.dto.MailSendResult;
import com.wipro.placement.student.dto.MailStatusView;
import com.wipro.placement.student.security.JwtService;
import com.wipro.placement.student.security.SecurityConfig;
import com.wipro.placement.student.service.AdminMailService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Only the ADMIN can write e-mails to candidates and recruiters, and see the mail log
@WebMvcTest(controllers = MailController.class,
        properties = {"eureka.client.enabled=false", "spring.cloud.discovery.enabled=false",
                "app.jwt.secret=" + TestTokens.SECRET})
@Import({SecurityConfig.class, JwtService.class})
class MailControllerSecurityTest {

    private static final String MAIL = """
            {"audience":"STUDENTS","subject":"Talk on Monday","message":"Seminar hall, 10:00","alsoNotify":false}""";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AdminMailService service;

    @Test
    void student_and_faculty_cannotSendMail_403() throws Exception {
        mockMvc.perform(post("/mail/send").header("Authorization", TestTokens.student(5))
                .contentType(MediaType.APPLICATION_JSON).content(MAIL)).andExpect(status().isForbidden());
        mockMvc.perform(post("/mail/send").header("Authorization", TestTokens.faculty())
                .contentType(MediaType.APPLICATION_JSON).content(MAIL)).andExpect(status().isForbidden());
        mockMvc.perform(get("/mail/log").header("Authorization", TestTokens.faculty())).andExpect(status().isForbidden());
        mockMvc.perform(post("/mail/test").header("Authorization", TestTokens.student(5))).andExpect(status().isForbidden());
        verify(service, never()).send(any(), any());
    }

    @Test
    void admin_sends_201() throws Exception {
        when(service.send(any(), any())).thenReturn(new MailSendResult(1, 12, 0, true, "Sending"));
        mockMvc.perform(post("/mail/send").header("Authorization", TestTokens.admin())
                        .contentType(MediaType.APPLICATION_JSON).content(MAIL))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.recipients").value(12));
    }

    @Test
    void emptySubject_400_withFieldError() throws Exception {
        mockMvc.perform(post("/mail/send").header("Authorization", TestTokens.admin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"audience\":\"STAFF\",\"subject\":\" \",\"message\":\"Hi\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.subject").value("Subject is required"));
        verify(service, never()).send(any(), any());
    }

    @Test
    void admin_seesWhetherMailIsOn() throws Exception {
        when(service.status()).thenReturn(new MailStatusView(false, "akhimarepalli666@gmail.com", "smtp.gmail.com",
                "The Google app password is missing", 0, 0, 3));
        mockMvc.perform(get("/mail/status").header("Authorization", TestTokens.admin()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.on").value(false))
                .andExpect(jsonPath("$.from").value("akhimarepalli666@gmail.com"));
    }
}
