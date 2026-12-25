package com.wipro.marksservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

// Exercise 6 (Day 09): OpenFeign client.
// We only write the interface; Feign creates the HTTP code.
// name = the Eureka service name, so no host or port is written here:
// Spring Cloud LoadBalancer asks Eureka for the instances of "student-service" and picks one.
@FeignClient(name = "student-service")
public interface StudentClient {

    @GetMapping("/students/{id}")
    StudentDto getStudent(@PathVariable("id") int id);
}
