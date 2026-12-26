package com.wipro.placement.application.controller;

import com.wipro.placement.application.TestTokens;
import com.wipro.placement.application.dto.ReportSummary;
import com.wipro.placement.application.security.JwtService;
import com.wipro.placement.application.security.SecurityConfig;
import com.wipro.placement.application.service.PlacementRecordService;
import com.wipro.placement.application.service.ReportService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = ReportController.class,
        properties = {"eureka.client.enabled=false", "spring.cloud.discovery.enabled=false",
                "app.jwt.secret=" + TestTokens.SECRET})
@Import({SecurityConfig.class, JwtService.class})
class ReportControllerSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ReportService reportService;

    @MockitoBean
    private PlacementRecordService recordService;

    @Test
    void student_cannotSeeReports_403() throws Exception {
        mockMvc.perform(get("/reports/summary").header("Authorization", TestTokens.student(5)))
                .andExpect(status().isForbidden());
    }

    @Test
    void admin_seesReport_200() throws Exception {
        when(reportService.summary()).thenReturn(new ReportSummary(10, 4, 40.0, 12.0, 8.0, 20, Map.of(), List.of(), List.of()));
        mockMvc.perform(get("/reports/summary").header("Authorization", TestTokens.admin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.placementPercentage").value(40.0));
    }
}
