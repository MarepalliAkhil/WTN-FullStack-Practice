package com.wipro.student.service;

import com.wipro.student.dto.DepartmentReport;
import com.wipro.student.dto.StudentRequest;
import com.wipro.student.entity.Address;
import com.wipro.student.entity.Course;
import com.wipro.student.entity.Department;
import com.wipro.student.entity.Student;
import com.wipro.student.repository.CourseRepository;
import com.wipro.student.repository.DepartmentRepository;
import com.wipro.student.repository.StudentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final DepartmentRepository departmentRepository;
    private final CourseRepository courseRepository;

    public StudentService(StudentRepository studentRepository,
                          DepartmentRepository departmentRepository,
                          CourseRepository courseRepository) {
        this.studentRepository = studentRepository;
        this.departmentRepository = departmentRepository;
        this.courseRepository = courseRepository;
    }

    // ---------- Pagination and sorting ----------

    public Page<Student> getStudentsPage(int page, int size, String sortBy, String direction) {
        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return studentRepository.findAll(pageable);
    }

    public List<Student> getSortedByName() {
        return studentRepository.findAll(Sort.by("studentName").ascending());
    }

    public List<Student> getSortedByMarks() {
        return studentRepository.findAll(Sort.by("marks").descending());
    }

    public Page<Student> getByDepartment(String department, int page, int size) {
        return studentRepository.findByDepartmentName(department,
                PageRequest.of(page, size, Sort.by("studentName")));
    }

    // ---------- CRUD ----------

    public Optional<Student> getStudentById(int id) {
        return studentRepository.findById(id);
    }

    public Student addStudent(StudentRequest request) {
        return studentRepository.save(copyRequest(request, new Student()));
    }

    public Optional<Student> updateStudent(int id, StudentRequest request) {
        return studentRepository.findById(id)
                .map(student -> studentRepository.save(copyRequest(request, student)));
    }

    public boolean deleteStudent(int id) {
        if (!studentRepository.existsById(id)) {
            return false;
        }
        studentRepository.deleteById(id); // the address is deleted too (cascade)
        return true;
    }

    // ---------- JPQL queries ----------

    public List<Student> getByMarksBetween(double min, double max) {
        return studentRepository.findByMarksBetween(min, max);
    }

    public List<Student> getByCourse(String courseName) {
        return studentRepository.findByCourseName(courseName);
    }

    public List<Student> getByCity(String city) {
        return studentRepository.findByCity(city);
    }

    public List<DepartmentReport> getDepartmentReport() {
        return studentRepository.getDepartmentReport();
    }

    public List<Student> getTopper() {
        return studentRepository.findTopper();
    }

    // ---------- Department -> students (One-to-Many) ----------

    public List<Department> getAllDepartments() {
        return departmentRepository.findAll();
    }

    // @Transactional keeps the database session open while the lazy students list is read
    @Transactional(readOnly = true)
    public Optional<List<Student>> getStudentsOfDepartment(int departmentId) {
        return departmentRepository.findById(departmentId)
                .map(department -> List.copyOf(department.getStudents()));
    }

    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }

    // Copies the request fields into the Student entity
    private Student copyRequest(StudentRequest request, Student student) {
        student.setStudentName(request.studentName());
        student.setEmail(request.email());
        student.setMarks(request.marks());

        Department department = request.departmentId() == null ? null
                : departmentRepository.findById(request.departmentId()).orElse(null);
        student.setDepartment(department);

        if (request.courseIds() != null) {
            student.setCourses(new HashSet<>(courseRepository.findAllById(request.courseIds())));
        }

        Address address = student.getAddress() == null ? new Address() : student.getAddress();
        address.setCity(request.city());
        address.setState(request.state());
        address.setPincode(request.pincode());
        student.setAddress(address);
        return student;
    }
}
