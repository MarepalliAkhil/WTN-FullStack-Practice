package com.wipro.placement.student.client;

import com.wipro.placement.student.dto.DriveDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

// OpenFeign client: "company-service" is looked up in Eureka and load-balanced.
// The caller's JWT is added by FeignTokenForwarding.
@FeignClient(name = "company-service")
public interface CompanyClient {

    @GetMapping("/drives/eligible")
    List<DriveDto> eligibleDrives(@RequestParam("branch") String branch, @RequestParam("cgpa") double cgpa,
                                  @RequestParam("backlogs") int backlogs,
                                  @RequestParam("graduationYear") int graduationYear,
                                  @RequestParam(value = "tenthPercent", required = false) Double tenthPercent,
                                  @RequestParam(value = "twelfthPercent", required = false) Double twelfthPercent);
}
