package com.wipro.marksservice.service;

import com.wipro.marksservice.client.CourseClient;
import com.wipro.marksservice.client.CourseDto;
import com.wipro.marksservice.client.StudentClient;
import com.wipro.marksservice.client.StudentDto;
import com.wipro.marksservice.dto.ReportCard;
import com.wipro.marksservice.entity.Marks;
import com.wipro.marksservice.entity.MarksSheet;
import com.wipro.marksservice.exception.BadReferenceException;
import com.wipro.marksservice.exception.NotFoundException;
import com.wipro.marksservice.exception.ServiceUnavailableException;
import com.wipro.marksservice.repository.MarksRepository;
import com.wipro.marksservice.repository.MarksSheetRepository;
import feign.FeignException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class MarksService {

    private final MarksRepository repository;
    private final StudentClient studentClient;
    private final CourseClient courseClient;
    private final MarksSheetRepository marksSheetRepository;

    public MarksService(MarksRepository repository, StudentClient studentClient, CourseClient courseClient, MarksSheetRepository marksSheetRepository) {
        this.repository = repository;
        this.studentClient = studentClient;
        this.courseClient = courseClient;
        this.marksSheetRepository = marksSheetRepository;
    }

    public List<Marks> getAll() {
        return repository.findAll();
    }

    public Marks getById(int id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException(id));
    }

    public List<Marks> findByStudentId(Integer studentId) {
        return repository.findByStudentId(studentId);
    }

    public Marks add(Marks marks) {
        checkReferences(marks);
        marks.setMarksId(null);
        return repository.save(marks);
    }

    public Marks update(int id, Marks marks) {
        getById(id);
        checkReferences(marks);
        marks.setMarksId(id);
        return repository.save(marks);
    }

    public void delete(int id) {
        getById(id);
        repository.deleteById(id);
    }

    // Service-to-service communication: ask the other services, through Feign + LoadBalancer
    private void checkReferences(Marks marks) {
        fetchStudent(marks.getStudentId());
        fetchCourse(marks.getCourseId());
    }

    private StudentDto fetchStudent(int id) {
        try {
            return studentClient.getStudent(id);
        } catch (FeignException.NotFound e) {
            throw new BadReferenceException("Student " + id + " does not exist in Student Service");
        } catch (FeignException e) {
            throw new ServiceUnavailableException("Student Service is not available: " + e.getMessage());
        }
    }

    private CourseDto fetchCourse(int id) {
        try {
            return courseClient.getCourse(id);
        } catch (FeignException.NotFound e) {
            throw new BadReferenceException("Course " + id + " does not exist in Course Service");
        } catch (FeignException e) {
            throw new ServiceUnavailableException("Course Service is not available: " + e.getMessage());
        }
    }

    public ReportCard reportCard(int studentId) {
        StudentDto student = fetchStudent(studentId);
        List<ReportCard.Line> lines = repository.findByStudentId(studentId).stream()
                .map(m -> {
                    CourseDto c = fetchCourse(m.getCourseId());
                    return new ReportCard.Line(c.courseId(), c.courseName(), c.credits(), m.getScore());
                })
                .toList();
        double average = lines.stream().mapToDouble(ReportCard.Line::score).average().orElse(0);
        String result = lines.isEmpty() ? "No marks yet" : lines.stream().allMatch(l -> l.score() >= 40) ? "Pass" : "Fail";
        return new ReportCard(student.studentId(), student.studentName(), student.department(), lines,
                Math.round(average * 100) / 100.0, result);
    }

    // which instance of Course Service answers this call (LoadBalancer demo)
    public Map<String, String> courseServiceInstance() {
        try {
            return courseClient.instance();
        } catch (FeignException e) {
            throw new ServiceUnavailableException("Course Service is not available: " + e.getMessage());
        }
    }

    // students whose registration event arrived through Kafka
    public List<MarksSheet> getMarksSheets() {
        return marksSheetRepository.findAll();
    }
}
