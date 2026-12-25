package com.wipro.monolith.common;

import com.wipro.monolith.course.Course;
import com.wipro.monolith.course.CourseRepository;
import com.wipro.monolith.department.Department;
import com.wipro.monolith.department.DepartmentRepository;
import com.wipro.monolith.marks.Marks;
import com.wipro.monolith.marks.MarksRepository;
import com.wipro.monolith.student.Student;
import com.wipro.monolith.student.StudentRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

// Sample data for all four modules, added on the first run only
@Component
public class SampleDataLoader implements CommandLineRunner {

    private final DepartmentRepository departments;
    private final StudentRepository students;
    private final CourseRepository courses;
    private final MarksRepository marks;

    public SampleDataLoader(DepartmentRepository departments, StudentRepository students,
                            CourseRepository courses, MarksRepository marks) {
        this.departments = departments;
        this.students = students;
        this.courses = courses;
        this.marks = marks;
    }

    @Override
    public void run(String... args) {
        if (departments.count() > 0) {
            return;
        }
        Department cse = departments.save(new Department("CSE", "Computer Science and Engineering"));
        Department ece = departments.save(new Department("ECE", "Electronics and Communication Engineering"));

        Student ravi = students.save(new Student("Ravi Kumar", "ravi@example.com", cse));
        Student priya = students.save(new Student("Priya Sharma", "priya@example.com", ece));
        students.save(new Student("Kiran Rao", "kiran@example.com", cse));

        Course java = courses.save(new Course("Java", 4, cse));
        Course dbms = courses.save(new Course("DBMS", 3, cse));
        Course networks = courses.save(new Course("Networks", 3, ece));

        marks.save(new Marks(ravi, java, 85));
        marks.save(new Marks(ravi, dbms, 78));
        marks.save(new Marks(priya, networks, 91.5));
        marks.save(new Marks(priya, java, 88));
    }
}
