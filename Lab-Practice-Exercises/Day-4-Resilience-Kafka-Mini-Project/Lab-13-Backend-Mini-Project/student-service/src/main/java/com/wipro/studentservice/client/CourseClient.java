package com.wipro.studentservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

// OpenFeign client: "course-service" is looked up in Eureka; LoadBalancer picks an instance
@FeignClient(name = "course-service")
public interface CourseClient {

    @GetMapping("/courses/department/{department}")
    List<CourseDto> getCoursesByDepartment(@PathVariable("department") String department);
}
