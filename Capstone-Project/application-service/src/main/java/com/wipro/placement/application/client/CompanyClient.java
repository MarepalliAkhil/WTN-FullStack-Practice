package com.wipro.placement.application.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

// OpenFeign client: "company-service" is found through Eureka; the caller's JWT is forwarded
@FeignClient(name = "company-service")
public interface CompanyClient {

    @GetMapping("/drives/{id}")
    DriveDto getDrive(@PathVariable("id") int id);

    @GetMapping("/drives")
    List<DriveDto> drivesByStatus(@RequestParam("status") String status);
}
