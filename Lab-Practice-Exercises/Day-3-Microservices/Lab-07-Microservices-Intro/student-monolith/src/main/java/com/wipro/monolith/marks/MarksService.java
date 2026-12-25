package com.wipro.monolith.marks;

import com.wipro.monolith.course.Course;
import com.wipro.monolith.course.CourseService;
import com.wipro.monolith.student.Student;
import com.wipro.monolith.student.StudentService;
import org.springframework.stereotype.Service;

import java.util.List;

// Marks module depends on the Student AND Course modules (direct method calls inside one JVM)
@Service
public class MarksService {

    private final MarksRepository repository;
    private final StudentService studentService;
    private final CourseService courseService;

    public MarksService(MarksRepository repository, StudentService studentService, CourseService courseService) {
        this.repository = repository;
        this.studentService = studentService;
        this.courseService = courseService;
    }

    public List<Marks> getAll() {
        return repository.findAll();
    }

    public Marks add(MarksRequest request) {
        Student student = studentService.getById(request.studentId()); // 404 if missing
        Course course = courseService.getById(request.courseId());     // 404 if missing
        return repository.save(new Marks(student, course, request.score()));
    }

    public ReportCard reportCard(int studentId) {
        Student student = studentService.getById(studentId);
        List<ReportCard.Line> lines = repository.findByStudentStudentId(studentId).stream()
                .map(m -> new ReportCard.Line(m.getCourse().getCourseName(), m.getCourse().getCredits(), m.getScore()))
                .toList();
        double average = lines.stream().mapToDouble(ReportCard.Line::score).average().orElse(0);
        String result = lines.isEmpty() ? "No marks yet" : lines.stream().allMatch(l -> l.score() >= 40) ? "Pass" : "Fail";
        return new ReportCard(student.getStudentId(), student.getStudentName(),
                student.getDepartment().getName(), lines, Math.round(average * 100) / 100.0, result);
    }
}
