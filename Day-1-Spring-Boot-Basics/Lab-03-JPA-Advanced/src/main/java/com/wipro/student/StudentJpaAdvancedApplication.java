package com.wipro.student;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.web.config.EnableSpringDataWebSupport;

import static org.springframework.data.web.config.EnableSpringDataWebSupport.PageSerializationMode.VIA_DTO;

// VIA_DTO gives a clean, stable JSON format for Page results
@SpringBootApplication
@EnableSpringDataWebSupport(pageSerializationMode = VIA_DTO)
public class StudentJpaAdvancedApplication {

    public static void main(String[] args) {
        SpringApplication.run(StudentJpaAdvancedApplication.class, args);
    }
}
