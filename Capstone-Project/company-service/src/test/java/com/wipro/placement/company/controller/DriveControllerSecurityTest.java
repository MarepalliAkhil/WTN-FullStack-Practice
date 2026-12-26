package com.wipro.placement.company.controller;

import com.wipro.placement.company.TestTokens;
import com.wipro.placement.company.dto.DriveRequest;
import com.wipro.placement.company.security.JwtService;
import com.wipro.placement.company.security.SecurityConfig;
import com.wipro.placement.company.service.DriveService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Role-based authorization and validation of the drive API (real SecurityConfig + JWT filter, mocked service)
@WebMvcTest(controllers = DriveController.class,
        properties = {"eureka.client.enabled=false", "spring.cloud.discovery.enabled=false",
                "app.jwt.secret=" + TestTokens.SECRET})
@Import({SecurityConfig.class, JwtService.class})
class DriveControllerSecurityTest {

    private static final String VALID = """
            {"companyId":1,"jobRole":"Systems Engineer","jobType":"FULL_TIME","packageLpa":6.5,"minCgpa":6.5,
             "maxBacklogs":0,"graduationYear":2027,"branches":["CSE","IT"],"lastDateToApply":"2027-01-10",
             "driveDate":"2027-01-20","status":"OPEN","rounds":[{"name":"Online test"},{"name":"HR interview"}]}""";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DriveService service;

    @Test
    void noToken_401() throws Exception {
        mockMvc.perform(get("/drives")).andExpect(status().isUnauthorized());
    }

    @Test
    void student_canReadDrives_200() throws Exception {
        when(service.search(any())).thenReturn(List.of());
        mockMvc.perform(get("/drives").header("Authorization", TestTokens.student(5))).andExpect(status().isOk());
    }

    @Test
    void student_cannotCreateDrive_403() throws Exception {
        mockMvc.perform(post("/drives").header("Authorization", TestTokens.student(5))
                        .contentType(MediaType.APPLICATION_JSON).content(VALID))
                .andExpect(status().isForbidden());
        verify(service, never()).create(any());
    }

    @Test
    void faculty_cannotCreateDrive_403() throws Exception {
        mockMvc.perform(post("/drives").header("Authorization", TestTokens.faculty())
                        .contentType(MediaType.APPLICATION_JSON).content(VALID))
                .andExpect(status().isForbidden());
    }

    @Test
    void admin_createsDrive_201() throws Exception {
        mockMvc.perform(post("/drives").header("Authorization", TestTokens.admin())
                        .contentType(MediaType.APPLICATION_JSON).content(VALID))
                .andExpect(status().isCreated());
        verify(service).create(any(DriveRequest.class));
    }

    @Test
    void admin_invalidDrive_400_withFieldErrors() throws Exception {
        String invalid = """
                {"companyId":1,"jobRole":"","jobType":"FULL_TIME","packageLpa":6.5,"minCgpa":11,
                 "maxBacklogs":0,"graduationYear":2027,"branches":[],"lastDateToApply":"2027-01-10",
                 "driveDate":"2027-01-05"}""";
        mockMvc.perform(post("/drives").header("Authorization", TestTokens.admin())
                        .contentType(MediaType.APPLICATION_JSON).content(invalid))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.jobRole").value("Job role is required"))
                .andExpect(jsonPath("$.fieldErrors.minCgpa").value("Minimum CGPA must be between 0 and 10"))
                .andExpect(jsonPath("$.fieldErrors.branches").value("Select at least one branch"))
                .andExpect(jsonPath("$.fieldErrors.driveDateValid").value("Drive date must be on or after the last date to apply"));
        verify(service, never()).create(any());
    }

    @Test
    void admin_driveWithoutRounds_orChoiceWithoutOptions_400() throws Exception {
        String invalid = """
                {"companyId":1,"jobRole":"SDE","jobType":"FULL_TIME","packageLpa":6.5,"baseSalaryLpa":9,"minCgpa":6,
                 "maxBacklogs":0,"graduationYear":2027,"branches":["CSE"],"lastDateToApply":"2027-01-10",
                 "rounds":[],"questions":[{"text":"City?","type":"CHOICE","options":["Pune"]}]}""";
        mockMvc.perform(post("/drives").header("Authorization", TestTokens.admin())
                        .contentType(MediaType.APPLICATION_JSON).content(invalid))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.rounds").value("Add at least one selection round"))
                .andExpect(jsonPath("$.fieldErrors['questions[0].optionsValid']")
                        .value("A CHOICE question needs at least two options"))
                .andExpect(jsonPath("$.fieldErrors.baseSalaryValid").value("Base salary cannot be more than the CTC"));
        verify(service, never()).create(any());
    }
}
