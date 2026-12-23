package com.wipro.student.dto;

import java.util.List;

// The JSON a client sends to add or update a student.
// The department and courses are given by their ids.
public record StudentRequest(
        String studentName,
        String email,
        double marks,
        Integer departmentId,
        List<Integer> courseIds,
        String city,
        String state,
        String pincode) {
}
