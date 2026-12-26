package com.wipro.placement.application.controller;

import com.wipro.placement.application.TestTokens;
import com.wipro.placement.application.assistant.AssistantController;
import com.wipro.placement.application.assistant.AssistantService;
import com.wipro.placement.application.assistant.GeminiClient;
import com.wipro.placement.application.security.JwtService;
import com.wipro.placement.application.security.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = AssistantController.class,
        properties = {"eureka.client.enabled=false", "spring.cloud.discovery.enabled=false",
                "app.jwt.secret=" + TestTokens.SECRET})
@Import({SecurityConfig.class, JwtService.class})
class AssistantControllerSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AssistantService service;

    @MockitoBean
    private GeminiClient gemini;

    @Test
    void student_asks_200() throws Exception {
        when(service.chat(any(), eq("Which jobs am I eligible for?")))
                .thenReturn(new AssistantService.Reply("You are eligible for 2", List.of(), "built-in"));
        mockMvc.perform(post("/assistant/chat").header("Authorization", TestTokens.student(5))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"message\":\"Which jobs am I eligible for?\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.answer").value("You are eligible for 2"));
    }

    @Test
    void faculty_403_noToken_401_emptyQuestion_400() throws Exception {
        mockMvc.perform(post("/assistant/chat").header("Authorization", TestTokens.faculty())
                .contentType(MediaType.APPLICATION_JSON).content("{\"message\":\"hi\"}")).andExpect(status().isForbidden());
        mockMvc.perform(post("/assistant/chat").contentType(MediaType.APPLICATION_JSON).content("{\"message\":\"hi\"}"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(post("/assistant/chat").header("Authorization", TestTokens.student(5))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"message\":\" \"}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.fieldErrors.message").value("Type a question"));
    }

    @Test
    void skills_forEveryLoggedInUser() throws Exception {
        mockMvc.perform(get("/assistant/skills").header("Authorization", TestTokens.faculty()))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].name").value("Java"));
    }
}
