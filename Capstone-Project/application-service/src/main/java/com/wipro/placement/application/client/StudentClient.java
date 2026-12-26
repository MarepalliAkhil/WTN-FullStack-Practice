package com.wipro.placement.application.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

// OpenFeign client: "student-service" is found through Eureka; the caller's JWT is forwarded
@FeignClient(name = "student-service")
public interface StudentClient {

    @GetMapping("/students/{id}")
    StudentDto getStudent(@PathVariable("id") int id);

    // the logged-in student's own resume (the student's token is forwarded)
    @GetMapping("/students/me/resumes/{resumeId}")
    ResumeDto myResume(@PathVariable("resumeId") int resumeId);

    // all of the logged-in student's resumes (for the assistant)
    @GetMapping("/students/me/resumes")
    java.util.List<ResumeDto> myResumes();
}
