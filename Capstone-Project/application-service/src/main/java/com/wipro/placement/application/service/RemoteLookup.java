package com.wipro.placement.application.service;

import com.wipro.placement.application.client.CompanyClient;
import com.wipro.placement.application.client.DriveDto;
import com.wipro.placement.application.client.ResumeDto;
import com.wipro.placement.application.client.StudentClient;
import com.wipro.placement.application.client.StudentDto;
import com.wipro.placement.application.exception.Errors;
import feign.FeignException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

// Service-to-service calls through OpenFeign (+ Eureka + LoadBalancer), with clear errors:
// not found -> 404/400, refused -> 403, service down -> 503 (an application is never accepted unchecked)
@Component
public class RemoteLookup {

    private final StudentClient studentClient;
    private final CompanyClient companyClient;

    public RemoteLookup(StudentClient studentClient, CompanyClient companyClient) {
        this.studentClient = studentClient;
        this.companyClient = companyClient;
    }

    public StudentDto student(int id) {
        try {
            return studentClient.getStudent(id);
        } catch (FeignException.NotFound e) {
            throw Errors.badRequest("Student profile " + id + " was not found");
        } catch (FeignException.Unauthorized | FeignException.Forbidden e) {
            throw new AccessDeniedException("Student Service refused access to student " + id);
        } catch (FeignException e) {
            throw Errors.unavailable("Student Service is not available right now. Please try again later.");
        }
    }

    // the logged-in student's own resume; 404 means it is not one of the student's resumes
    public ResumeDto myResume(int resumeId) {
        try {
            return studentClient.myResume(resumeId);
        } catch (FeignException.NotFound e) {
            throw Errors.badRequest("Resume " + resumeId + " was not found in your resumes");
        } catch (FeignException.Unauthorized | FeignException.Forbidden e) {
            throw new AccessDeniedException("Student Service refused access to resume " + resumeId);
        } catch (FeignException e) {
            throw Errors.unavailable("Student Service is not available right now. Please try again later.");
        }
    }

    // the student's resumes; an empty list when Student Service does not answer (the assistant still works)
    public java.util.List<ResumeDto> myResumes() {
        try {
            return studentClient.myResumes();
        } catch (FeignException e) {
            return java.util.List.of();
        }
    }

    public DriveDto drive(int id) {
        try {
            return companyClient.getDrive(id);
        } catch (FeignException.NotFound e) {
            throw Errors.notFound("Drive not found with id " + id);
        } catch (FeignException.Unauthorized | FeignException.Forbidden e) {
            throw new AccessDeniedException("Company Service refused access to drive " + id);
        } catch (FeignException e) {
            throw Errors.unavailable("Company Service is not available right now. Please try again later.");
        }
    }
}
