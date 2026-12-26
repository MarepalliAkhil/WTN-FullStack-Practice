package com.wipro.marksservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

// Marks Service: port 8083, database marks_service_db, registers with Eureka as "marks-service"
@EnableFeignClients
@SpringBootApplication
public class MarksServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(MarksServiceApplication.class, args);
    }
}
