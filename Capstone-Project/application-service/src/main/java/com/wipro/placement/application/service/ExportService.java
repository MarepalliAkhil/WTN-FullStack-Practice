package com.wipro.placement.application.service;

import com.wipro.placement.application.entity.ApplicationAnswer;
import com.wipro.placement.application.entity.JobApplication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

// The applicants of a drive as a CSV file (opens in Excel), for the recruiter
@Service
public class ExportService {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final ApplicationService applicationService;

    public ExportService(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @Transactional(readOnly = true)
    public String csv(int driveId) {
        List<JobApplication> apps = applicationService.find(driveId, null);
        // one column per question of the drive, in question order
        Map<Integer, String> questions = new TreeMap<>();
        apps.forEach(a -> a.getAnswers().forEach(x ->
                questions.putIfAbsent(x.getQuestionNo() == null ? x.getQuestionId() : x.getQuestionNo(),
                        x.getQuestionText())));

        List<String> header = new ArrayList<>(List.of("Application ID", "Roll number", "Name", "Email", "Phone",
                "Branch", "Passing year", "CGPA", "Backlogs", "10th %", "12th %", "Skills", "Resume", "Stage",
                "Remarks", "Applied at"));
        header.addAll(questions.values());
        StringBuilder csv = new StringBuilder("\uFEFF"); // BOM: Excel opens the file as UTF-8
        csv.append(line(header));
        for (JobApplication a : apps) {
            List<String> row = new ArrayList<>(List.of(str(a.getApplicationId()), str(a.getRollNumber()),
                    str(a.getStudentName()), str(a.getEmail()), str(a.getPhone()), str(a.getBranch()),
                    str(a.getGraduationYear()), str(a.getCgpa()), str(a.getBacklogs()), str(a.getTenthPercent()),
                    str(a.getTwelfthPercent()), str(a.getSkills()), str(a.getResumeTitle()), a.stage(),
                    str(a.getRemarks()), a.getAppliedAt() == null ? "" : TIME.format(a.getAppliedAt())));
            for (Integer no : questions.keySet()) {
                row.add(a.getAnswers().stream()
                        .filter(x -> Objects.equals(x.getQuestionNo() == null ? x.getQuestionId() : x.getQuestionNo(), no))
                        .map(ApplicationAnswer::getAnswer).findFirst().orElse(""));
            }
            csv.append(line(row));
        }
        return csv.toString();
    }

    private static String line(List<String> cells) {
        return String.join(",", cells.stream().map(ExportService::cell).toList()) + "\r\n";
    }

    // quotes every cell; a cell starting with = + - @ gets a leading ' so Excel never runs it as a formula
    static String cell(String value) {
        String v = value == null ? "" : value;
        if (!v.isEmpty() && "=+-@\t\r".indexOf(v.charAt(0)) >= 0) {
            v = "'" + v;
        }
        return "\"" + v.replace("\"", "\"\"") + "\"";
    }

    private static String str(Object o) {
        return o == null ? "" : o.toString();
    }
}
