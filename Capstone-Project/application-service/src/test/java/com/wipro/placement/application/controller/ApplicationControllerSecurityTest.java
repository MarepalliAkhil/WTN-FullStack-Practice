package com.wipro.placement.application.controller;

import com.wipro.placement.application.TestTokens;
import com.wipro.placement.application.dto.ApplicationView;
import com.wipro.placement.application.dto.BulkActionResult;
import com.wipro.placement.application.entity.ApplicationStatus;
import com.wipro.placement.application.entity.JobApplication;
import com.wipro.placement.application.security.AuthUser;
import com.wipro.placement.application.security.JwtService;
import com.wipro.placement.application.security.SecurityConfig;
import com.wipro.placement.application.service.ApplicationService;
import com.wipro.placement.application.service.ExportService;
import com.wipro.placement.application.service.FeedService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Who may do what in the application API (real SecurityConfig + JWT filter, mocked services)
@WebMvcTest(controllers = ApplicationController.class,
        properties = {"eureka.client.enabled=false", "spring.cloud.discovery.enabled=false",
                "app.jwt.secret=" + TestTokens.SECRET})
@Import({SecurityConfig.class, JwtService.class})
class ApplicationControllerSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ApplicationService service;

    @MockitoBean
    private FeedService feedService;

    @MockitoBean
    private ExportService exportService;

    private ApplicationView view(int studentId) {
        JobApplication a = new JobApplication();
        a.setApplicationId(9);
        a.setStudentId(studentId);
        a.setStatus(ApplicationStatus.APPLIED);
        return ApplicationView.of(a);
    }

    @Test
    void student_appliesWithResumeAndAnswers_201() throws Exception {
        when(service.apply(any(AuthUser.class), any())).thenReturn(view(5));
        mockMvc.perform(post("/applications").header("Authorization", TestTokens.student(5))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"driveId\":3,\"resumeId\":7,\"answers\":[{\"questionId\":11,\"answer\":\"Yes\"}]}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.stage").value("Applied"));
    }

    @Test
    void applyWithoutDrive_400() throws Exception {
        mockMvc.perform(post("/applications").header("Authorization", TestTokens.student(5))
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.driveId").value("Drive is required"));
    }

    @Test
    void faculty_cannotApply_403() throws Exception {
        mockMvc.perform(post("/applications").header("Authorization", TestTokens.faculty())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"driveId\":3}"))
                .andExpect(status().isForbidden());
        verify(service, never()).apply(any(), any());
    }

    @Test
    void student_cannotAdvance_403_faculty_oneClick_200() throws Exception {
        mockMvc.perform(put("/applications/9/advance").header("Authorization", TestTokens.student(5)))
                .andExpect(status().isForbidden());
        when(service.advance(any(AuthUser.class), eq(9), isNull())).thenReturn(view(5));
        mockMvc.perform(put("/applications/9/advance").header("Authorization", TestTokens.faculty()))
                .andExpect(status().isOk());
    }

    @Test
    void faculty_bulkReject_200() throws Exception {
        when(service.bulk(any(AuthUser.class), any())).thenReturn(new BulkActionResult(List.of(1, 2), List.of()));
        mockMvc.perform(post("/applications/bulk").header("Authorization", TestTokens.faculty())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"applicationIds\":[1,2],\"action\":\"REJECT\",\"remarks\":\"Low test score\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.done.length()").value(2));
    }

    @Test
    void bulkWithoutIds_400() throws Exception {
        mockMvc.perform(post("/applications/bulk").header("Authorization", TestTokens.admin())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"applicationIds\":[],\"action\":\"ADVANCE\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.applicationIds").value("Select at least one application"));
    }

    @Test
    void faculty_cannotAnswerAnOffer_403_student_can() throws Exception {
        mockMvc.perform(put("/applications/9/offer").header("Authorization", TestTokens.faculty())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"accept\":true}"))
                .andExpect(status().isForbidden());
        when(service.respondToOffer(any(AuthUser.class), eq(9), eq(true))).thenReturn(view(5));
        mockMvc.perform(put("/applications/9/offer").header("Authorization", TestTokens.student(5))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"accept\":true}"))
                .andExpect(status().isOk());
    }

    @Test
    void csvExport_staffOnly() throws Exception {
        when(exportService.csv(3)).thenReturn("\"Application ID\"\r\n");
        mockMvc.perform(get("/applications/export?driveId=3").header("Authorization", TestTokens.faculty()))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", "attachment; filename=\"drive-3-applicants.csv\""))
                .andExpect(content().string("\"Application ID\"\r\n"));
        mockMvc.perform(get("/applications/export?driveId=3").header("Authorization", TestTokens.student(5)))
                .andExpect(status().isForbidden());
    }

    @Test
    void student_cannotListAllApplications_403_butSeesOwnFeed() throws Exception {
        mockMvc.perform(get("/applications").header("Authorization", TestTokens.student(5)))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/applications/me/feed").header("Authorization", TestTokens.student(5)))
                .andExpect(status().isOk());
        mockMvc.perform(get("/applications/me/feed").header("Authorization", TestTokens.faculty()))
                .andExpect(status().isForbidden());
    }

    @Test
    void otherStudentsApplication_403() throws Exception {
        when(service.view(any(AuthUser.class), anyInt())).thenThrow(new AccessDeniedException("no"));
        mockMvc.perform(get("/applications/9").header("Authorization", TestTokens.student(6)))
                .andExpect(status().isForbidden());
    }

    @Test
    void noToken_401() throws Exception {
        mockMvc.perform(get("/applications/me")).andExpect(status().isUnauthorized());
    }
}
