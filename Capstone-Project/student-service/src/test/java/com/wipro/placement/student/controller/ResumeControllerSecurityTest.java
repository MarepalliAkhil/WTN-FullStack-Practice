package com.wipro.placement.student.controller;

import com.wipro.placement.student.TestTokens;
import com.wipro.placement.student.dto.ResumeView;
import com.wipro.placement.student.entity.Resume;
import com.wipro.placement.student.security.JwtService;
import com.wipro.placement.student.security.SecurityConfig;
import com.wipro.placement.student.service.ResumeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Resume upload and download: who may do what
@WebMvcTest(controllers = ResumeController.class,
        properties = {"eureka.client.enabled=false", "spring.cloud.discovery.enabled=false",
                "app.jwt.secret=" + TestTokens.SECRET})
@Import({SecurityConfig.class, JwtService.class})
class ResumeControllerSecurityTest {

    private static final byte[] PDF = "%PDF-1.4 test".getBytes();

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ResumeService service;

    @Test
    void student_uploadsOwnResume_201() throws Exception {
        when(service.upload(eq(5), eq("Java resume"), any())).thenReturn(
                new ResumeView(1, 5, "Java resume", "java.pdf", PDF.length, true, LocalDateTime.now()));

        mockMvc.perform(multipart("/students/me/resumes")
                        .file(new MockMultipartFile("file", "java.pdf", "application/pdf", PDF))
                        .param("title", "Java resume")
                        .header("Authorization", TestTokens.student(5)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.defaultResume").value(true));
    }

    @Test
    void faculty_cannotUseTheStudentsResumeList_403() throws Exception {
        mockMvc.perform(get("/students/me/resumes").header("Authorization", TestTokens.faculty()))
                .andExpect(status().isForbidden());
    }

    @Test
    void faculty_opensApplicantsResumePdf_200_student_403() throws Exception {
        Resume r = new Resume(5, "Java resume", "java.pdf", PDF);
        when(service.file(5, 1)).thenReturn(r);

        mockMvc.perform(get("/students/5/resumes/1/file").header("Authorization", TestTokens.faculty()))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "application/pdf"))
                .andExpect(header().string("Content-Disposition", "inline; filename=\"java.pdf\""));

        mockMvc.perform(get("/students/5/resumes/1/file").header("Authorization", TestTokens.student(5)))
                .andExpect(status().isForbidden());
        verify(service, never()).file(anyInt(), eq(2));
    }

    @Test
    void noToken_401() throws Exception {
        mockMvc.perform(get("/students/me/resumes")).andExpect(status().isUnauthorized());
    }
}
