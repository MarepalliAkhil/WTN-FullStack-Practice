package com.wipro.marksservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Map;

@FeignClient(name = "course-service")
public interface CourseClient {

    @GetMapping("/courses/{id}")
    CourseDto getCourse(@PathVariable("id") int id);

    // tells which instance (port) of Course Service answered
    @GetMapping("/courses/instance")
    Map<String, String> instance();
}
