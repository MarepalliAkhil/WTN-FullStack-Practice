package com.wipro.placement.student.dto;

import com.wipro.placement.student.security.Role;

// The logged-in user: displayName is the student's name, or the e-mail for staff
public record MeResponse(String email, Role role, Integer studentId, String displayName) {
}
