package com.wipro.student.config;

import com.wipro.student.entity.Address;
import com.wipro.student.entity.Course;
import com.wipro.student.entity.Department;
import com.wipro.student.entity.Student;
import com.wipro.student.repository.CourseRepository;
import com.wipro.student.repository.DepartmentRepository;
import com.wipro.student.repository.StudentRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

// Adds sample departments, courses and students the first time the application runs
@Component
public class SampleDataLoader implements CommandLineRunner {

    private final StudentRepository studentRepository;
    private final DepartmentRepository departmentRepository;
    private final CourseRepository courseRepository;

    public SampleDataLoader(StudentRepository studentRepository,
                            DepartmentRepository departmentRepository,
                            CourseRepository courseRepository) {
        this.studentRepository = studentRepository;
        this.departmentRepository = departmentRepository;
        this.courseRepository = courseRepository;
    }

    @Override
    public void run(String... args) {
        if (studentRepository.count() > 0) {
            return;
        }
        Department cse = departmentRepository.save(new Department("CSE"));
        Department ece = departmentRepository.save(new Department("ECE"));
        Department it = departmentRepository.save(new Department("IT"));

        Course java = courseRepository.save(new Course("Java", 4));
        Course dbms = courseRepository.save(new Course("DBMS", 3));
        Course react = courseRepository.save(new Course("React", 3));
        Course networks = courseRepository.save(new Course("Networks", 3));

        studentRepository.saveAll(List.of(
                student("Ravi Kumar", "ravi@example.com", 85, cse, "Vijayawada", Set.of(java, dbms)),
                student("Priya Sharma", "priya@example.com", 91.5, ece, "Guntur", Set.of(networks)),
                student("Kiran Rao", "kiran@example.com", 72, cse, "Vijayawada", Set.of(java, react)),
                student("Sneha Reddy", "sneha@example.com", 64, it, "Hyderabad", Set.of(dbms, react)),
                student("Arjun Varma", "arjun@example.com", 88, ece, "Guntur", Set.of(java, networks)),
                student("Divya Teja", "divya@example.com", 79, it, "Vizag", Set.of(react)),
                student("Manoj Kumar", "manoj@example.com", 95, cse, "Hyderabad", Set.of(java, dbms, react)),
                student("Lakshmi Devi", "lakshmi@example.com", 58, ece, "Vijayawada", Set.of(dbms))));
    }

    private Student student(String name, String email, double marks, Department department,
                            String city, Set<Course> courses) {
        Student student = new Student(name, email, marks);
        student.setDepartment(department);
        student.setAddress(addressOf(city));
        student.setCourses(new HashSet<>(courses));
        return student;
    }

    private Address addressOf(String city) {
        return switch (city) {
            case "Hyderabad" -> new Address(city, "Telangana", "500001");
            case "Guntur" -> new Address(city, "Andhra Pradesh", "522001");
            case "Vizag" -> new Address(city, "Andhra Pradesh", "530001");
            default -> new Address(city, "Andhra Pradesh", "520001");
        };
    }
}
