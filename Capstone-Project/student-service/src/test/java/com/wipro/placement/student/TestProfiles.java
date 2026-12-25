package com.wipro.placement.student;

import com.wipro.placement.student.dto.ProfileRequest;
import com.wipro.placement.student.dto.RegisterRequest;
import com.wipro.placement.student.entity.Branch;
import com.wipro.placement.student.entity.Student;

// Ready-made profiles for the unit tests
public final class TestProfiles {

    private TestProfiles() {
    }

    public static ProfileRequest profile(double cgpa, String skills) {
        return new ProfileRequest("Ravi Kumar", "9876543210", Branch.CSE, 2027, cgpa, 0, 88.0, 91.0, skills, "",
                "https://www.linkedin.com/in/ravi", "");
    }

    public static RegisterRequest registration(String email, String roll) {
        return new RegisterRequest(roll, "Ravi Kumar", "9876543210", Branch.CSE, 2027, 8.4, 0, 88.0, 91.0,
                "Java, React", "", "", "", email, "Secret123");
    }

    public static Student student(int id, String email) {
        Student s = new Student();
        s.setStudentId(id);
        s.setRollNumber("23000" + id);
        s.setEmail(email);
        s.setFullName("Ravi Kumar");
        s.setPhone("9876543210");
        s.setBranch(Branch.CSE);
        s.setGraduationYear(2027);
        s.setCgpa(8.4);
        s.setBacklogs(0);
        s.setTenthPercent(88.0);
        s.setTwelfthPercent(91.0);
        s.setSkills("Java");
        return s;
    }
}
