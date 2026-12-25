package com.wipro.placement.student.dto;

import com.wipro.placement.student.entity.Branch;

// The profile fields shared by registration and profile update
public interface ProfileData {
    String fullName();

    String phone();

    Branch branch();

    Integer graduationYear();

    Double cgpa();

    Integer backlogs();

    Double tenthPercent();

    Double twelfthPercent();

    String skills();

    String resumeLink();

    String linkedinUrl();

    String githubUrl();
}
