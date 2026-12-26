package com.wipro.placement.application.security;

// The logged-in user, read from the JWT (subject = login e-mail). studentId is set only for STUDENT accounts.
public class AuthUser {

    private final String email;
    private final Role role;
    private final Integer studentId;

    public AuthUser(String email, Role role, Integer studentId) {
        this.email = email;
        this.role = role;
        this.studentId = studentId;
    }

    public String getEmail() {
        return email;
    }

    public Role getRole() {
        return role;
    }

    public Integer getStudentId() {
        return studentId;
    }

    public boolean isStaff() {
        return role == Role.ADMIN || role == Role.FACULTY;
    }

    // ADMIN and FACULTY may see any student; a STUDENT only his or her own data
    public boolean canSeeStudent(Integer id) {
        return isStaff() || (studentId != null && studentId.equals(id));
    }
}
