package com.wipro.placement.student.dto;

import com.wipro.placement.student.entity.AppUser;
import com.wipro.placement.student.security.Role;

import java.time.LocalDateTime;

// What the API shows about a login account: never the password hash.
// mainAdmin: the permanent main admin account, which cannot be deleted.
public record UserView(Integer userId, String email, Role role, Integer studentId, LocalDateTime createdAt,
                       boolean mainAdmin) {

    public static UserView of(AppUser u, boolean mainAdmin) {
        return new UserView(u.getUserId(), u.getEmail(), u.getRole(), u.getStudentId(), u.getCreatedAt(), mainAdmin);
    }
}
