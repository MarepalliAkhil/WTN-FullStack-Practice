package com.wipro.placement.application.service;

import com.wipro.placement.application.entity.ApplicationAnswer;
import com.wipro.placement.application.entity.ApplicationStatus;
import com.wipro.placement.application.entity.JobApplication;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ExportServiceTest {

    @Test
    void csv_hasOneRowPerApplicant_andOneColumnPerQuestion() {
        JobApplication a = new JobApplication();
        a.setApplicationId(40);
        a.setRollNumber("2300032442");
        a.setStudentName("Ravi \"RK\" Kumar");
        a.setStatus(ApplicationStatus.IN_PROCESS);
        a.setCurrentRound(1);
        a.setCurrentRoundName("Online test");
        a.setAppliedAt(LocalDateTime.of(2027, 1, 1, 9, 30));
        a.addAnswer(new ApplicationAnswer(11, 1, "Relocate?", "Yes"));
        ApplicationService apps = mock(ApplicationService.class);
        when(apps.find(3, null)).thenReturn(List.of(a));

        String[] lines = new ExportService(apps).csv(3).split("\r\n");

        assertEquals(2, lines.length);
        assertTrue(lines[0].startsWith("\uFEFF\"Application ID\",\"Roll number\",\"Name\""));
        assertTrue(lines[0].endsWith("\"Applied at\",\"Relocate?\""));
        assertTrue(lines[1].contains("\"Ravi \"\"RK\"\" Kumar\""));
        assertTrue(lines[1].contains("\"Round 1: Online test\""));
        assertTrue(lines[1].endsWith("\"2027-01-01 09:30\",\"Yes\""));
    }

    @Test
    void cell_neutralisesSpreadsheetFormulas() {
        assertEquals("\"'=HYPERLINK(1)\"", ExportService.cell("=HYPERLINK(1)"));
        assertEquals("\"'+91 98480\"", ExportService.cell("+91 98480"));
        assertEquals("\"\"", ExportService.cell(null));
    }
}
