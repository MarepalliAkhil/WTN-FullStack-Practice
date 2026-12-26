package com.wipro.placement.application.assistant;

import com.wipro.placement.application.TestData;
import com.wipro.placement.application.client.DriveDto;
import com.wipro.placement.application.client.ResumeDto;
import com.wipro.placement.application.dto.ApplicationView;
import com.wipro.placement.application.dto.EligibilityCheck;
import com.wipro.placement.application.dto.FeedResponse;
import com.wipro.placement.application.dto.MyApplicationView;
import com.wipro.placement.application.dto.ReportSummary;
import com.wipro.placement.application.entity.ApplicationStatus;
import com.wipro.placement.application.entity.JobApplication;
import com.wipro.placement.application.security.AuthUser;
import com.wipro.placement.application.security.Role;
import com.wipro.placement.application.service.ApplicationService;
import com.wipro.placement.application.service.FeedService;
import com.wipro.placement.application.service.RemoteLookup;
import com.wipro.placement.application.service.ReportService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// "today" is 1 January 2027; the student is Ravi Kumar, CSE, CGPA 8.4, skills "Java, SQL"
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AssistantServiceTest {

    private static final Clock CLOCK = Clock.fixed(Instant.parse("2027-01-01T06:00:00Z"), ZoneId.of("Asia/Kolkata"));
    private static final AuthUser RAVI = new AuthUser("ravi@university.edu", Role.STUDENT, 5);

    @Mock
    private FeedService feedService;
    @Mock
    private ApplicationService applicationService;
    @Mock
    private ReportService reportService;
    @Mock
    private RemoteLookup remote;
    @Mock
    private GeminiClient gemini;

    private AssistantService assistant;

    private static DriveDto amazon() {
        return new DriveDto(7, 4, "Amazon", "SDE-1", "FULL_TIME", "Hyderabad", "ON_SITE", 10, 18.0, null, null, 8.5, 0,
                2027, 80.0, 80.0, "Data structures, algorithms, Java or C++", true, List.of("CSE"), List.of("Stock options"),
                List.of(new DriveDto.Round(1, "Coding round", "ONLINE", LocalDate.of(2027, 1, 10), null),
                        new DriveDto.Round(2, "Bar raiser", "ONLINE", null, null)),
                List.of(), true, LocalDate.of(2027, 1, 5), null, "OPEN");
    }

    @BeforeEach
    void data() {
        assistant = new AssistantService(feedService, applicationService, reportService, remote, gemini, CLOCK);
        when(remote.student(5)).thenReturn(TestData.verified());
        DriveDto infosys = TestData.drive(); // Java, closes 15 Jan, eligible
        when(feedService.feed(RAVI)).thenReturn(new FeedResponse(true, null, List.of(
                new FeedResponse.Item(infosys, true, List.of(), null, null),
                new FeedResponse.Item(amazon(), false, List.of(new EligibilityCheck("CGPA", "8.5 or more", "8.4", false,
                        "CGPA 8.4 is below the required 8.5")), null, null))));
        JobApplication tcs = new JobApplication();
        tcs.setApplicationId(30);
        tcs.setCompanyName("TCS");
        tcs.setJobRole("Ninja Developer");
        tcs.setStatus(ApplicationStatus.IN_PROCESS);
        tcs.setCurrentRound(2);
        tcs.setCurrentRoundName("Technical interview");
        when(applicationService.mine(RAVI)).thenReturn(List.of(new MyApplicationView(ApplicationView.of(tcs), List.of(),
                List.of(new DriveDto.Round(1, "Online test", "ONLINE", null, null),
                        new DriveDto.Round(2, "Technical interview", "OFFLINE", LocalDate.of(2027, 1, 3), "Block C"),
                        new DriveDto.Round(3, "HR interview", "OFFLINE", null, null)),
                "OPEN", null, null, true)));
        when(reportService.summary()).thenReturn(new ReportSummary(40, 10, 25.0, 18.0, 7.2, 90,
                Map.of("APPLIED", 30L, "SELECTED", 10L), List.of(new ReportSummary.BranchStats("CSE", 12, 5, 41.67),
                new ReportSummary.BranchStats("ECE", 8, 1, 12.5)),
                List.of(new ReportSummary.CompanyStats("Wipro", 4, 7.0), new ReportSummary.CompanyStats("Amazon", 1, 18.0))));
        when(remote.myResumes()).thenReturn(List.of(new ResumeDto(1, 5, "Java developer", "java.pdf")));
    }

    @Test
    void understandsTheQuestions() {
        var c = assistant.new Context(RAVI);
        assertEquals(AssistantService.Intent.ELIGIBLE, assistant.intent("Which jobs am I eligible for?", c));
        assertEquals(AssistantService.Intent.JOBS, assistant.intent("show open drives", c));
        assertEquals(AssistantService.Intent.COMPANY, assistant.intent("tell me about amazon", c));
        assertEquals(AssistantService.Intent.INTERVIEW, assistant.intent("How do I prepare for Infosys?", c));
        assertEquals(AssistantService.Intent.INTERVIEW, assistant.intent("tips for my next round", c));
        assertEquals(AssistantService.Intent.APPLICATIONS, assistant.intent("what is my application status", c));
        assertEquals(AssistantService.Intent.STATISTICS, assistant.intent("placement statistics", c));
        assertEquals(AssistantService.Intent.SALARY, assistant.intent("highest paying jobs", c));
        assertEquals(AssistantService.Intent.DEADLINES, assistant.intent("which drives close soon", c));
        assertEquals(AssistantService.Intent.SKILLS, assistant.intent("Learn SQL", c));
        assertEquals(AssistantService.Intent.SKILLS, assistant.intent("what skills am I missing", c));
        assertEquals(AssistantService.Intent.OFFER, assistant.intent("do I have an offer?", c));
        assertEquals(AssistantService.Intent.PROFILE, assistant.intent("what is my cgpa", c));
        assertEquals(AssistantService.Intent.GREETING, assistant.intent("hi", c));
        assertEquals(AssistantService.Intent.UNKNOWN, assistant.intent("who won the cricket match", c));
    }

    @Test
    void eligible_listsTheEligibleDrives_andWhyNotTheOthers() {
        var r = assistant.chat(RAVI, "Which jobs am I eligible for?");
        assertTrue(r.answer().contains("eligible for **1** of 2 open drives"));
        assertTrue(r.answer().contains("Infosys - Systems Engineer"));
        assertTrue(r.answer().contains("Amazon - SDE-1**: CGPA 8.4 is below the required 8.5"));
        assertTrue(r.answer().contains("14 days left"));
        assertEquals("built-in", r.source());
    }

    @Test
    void company_detailsRoundsAndTheMissingSkills() {
        var r = assistant.chat(RAVI, "tell me about Amazon");
        assertTrue(r.answer().contains("**Amazon - SDE-1** (full time)"));
        assertTrue(r.answer().contains("1. Coding round → 2. Bar raiser"));
        assertTrue(r.answer().contains("not eligible**: CGPA 8.4 is below the required 8.5"));
        // "Data structures, algorithms, Java or C++": Ravi has Java, misses DSA and C++
        assertTrue(r.answer().contains("Skills to strengthen for this role: **Data Structures and Algorithms, C++**"));
    }

    @Test
    void applications_showTheCurrentRoundWithDateAndVenue() {
        var r = assistant.chat(RAVI, "show my applications");
        assertTrue(r.answer().contains("You have **1 application**: 1 in the rounds."));
        assertTrue(r.answer().contains("Now: Technical interview on 3 Jan 2027 at Block C (round 2 of 3)"));
    }

    @Test
    void skills_whatTheDrivesAskFor_andWhatToLearn() {
        var r = assistant.chat(RAVI, "What skills should I learn?");
        assertTrue(r.answer().contains("Your skills: Java, SQL."));
        assertTrue(r.answer().contains("- Java (2) ✅"));
        assertTrue(r.answer().contains("**Data Structures and Algorithms**"));
        assertEquals("Learn Data Structures and Algorithms", r.suggestions().get(0));

        var plan = assistant.chat(RAVI, "Learn Data Structures and Algorithms");
        assertTrue(plan.answer().contains("**4-step plan:**"));
        assertTrue(plan.answer().contains("https://neetcode.io/roadmap"));
        assertTrue(plan.answer().contains("Amazon - SDE-1"));
    }

    @Test
    void statistics_overall_myBranch_andTopRecruiters() {
        var r = assistant.chat(RAVI, "placement statistics");
        assertTrue(r.answer().contains("Placed: **10 of 40** students (25.0 %)"));
        assertTrue(r.answer().contains("Your branch CSE: 5 of 12 placed (41.67 %)"));
        assertTrue(r.answer().contains("Top recruiters: Wipro (4 offers), Amazon (1 offer)"));
    }

    @Test
    void unknownQuestion_withoutAI_givesHelp_andNeverCallsGemini() {
        var r = assistant.chat(RAVI, "who won the cricket match");
        assertTrue(r.answer().contains("I didn't understand"));
        verify(gemini, never()).ask(anyString(), anyString());
    }

    @Test
    void unknownQuestion_withAI_goesToGemini_withOnlyThisStudentsData() {
        when(gemini.enabled()).thenReturn(true);
        when(gemini.ask(anyString(), eq("How do I answer tell me about yourself?"))).thenReturn(Optional.of("Start with your name..."));
        ArgumentCaptor<String> prompt = ArgumentCaptor.forClass(String.class);

        var r = assistant.chat(RAVI, "How do I answer tell me about yourself?");

        assertEquals("gemini", r.source());
        assertEquals("Start with your name...", r.answer());
        verify(gemini).ask(prompt.capture(), any());
        assertTrue(prompt.getValue().contains("STUDENT: Ravi Kumar, CSE"));
        assertTrue(prompt.getValue().contains("Amazon - SDE-1"));
        assertFalse(prompt.getValue().contains("9876543210")); // no phone number or other personal details
    }

    @Test
    void skillCatalog_readsRequiredSkills() {
        assertEquals(List.of("Data Structures and Algorithms", "Java", "C++"),
                SkillCatalog.parse("Data structures, algorithms, Java or C++"));
        assertEquals(List.of("Spring Boot", "REST APIs", "SQL"), SkillCatalog.parse("spring boot / rest api; MySQL"));
        assertEquals(List.of(), SkillCatalog.parse("Any programming language"));
        assertEquals("SQL", SkillCatalog.mentionedIn("how do I learn sql fast").get(0).name());
    }
}
