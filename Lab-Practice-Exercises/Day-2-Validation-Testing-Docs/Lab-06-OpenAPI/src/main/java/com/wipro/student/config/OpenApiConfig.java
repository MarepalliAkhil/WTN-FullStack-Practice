package com.wipro.student.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

// General information shown at the top of Swagger UI
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI studentManagementOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Student Management API")
                        .version("1.0.0")
                        .description("REST API to create, read, update and delete students. "
                                + "Wipro TalentNext - Day 06 (Spring Boot, Spring Data JPA, MySQL).")
                        .contact(new Contact().name("Akhil Marepalli").url("https://github.com/MarepalliAkhil")))
                .servers(List.of(new Server().url("http://localhost:8080").description("Local server")));
    }
}
