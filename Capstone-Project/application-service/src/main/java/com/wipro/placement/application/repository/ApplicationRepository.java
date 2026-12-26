package com.wipro.placement.application.repository;

import com.wipro.placement.application.entity.ApplicationStatus;
import com.wipro.placement.application.entity.JobApplication;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ApplicationRepository extends JpaRepository<JobApplication, Integer> {

    boolean existsByStudentIdAndDriveId(Integer studentId, Integer driveId);

    List<JobApplication> findByStudentIdOrderByAppliedAtDesc(Integer studentId);

    List<JobApplication> findAllByOrderByAppliedAtDesc();

    List<JobApplication> findByDriveIdOrderByAppliedAtAsc(Integer driveId);

    List<JobApplication> findByStatusOrderByAppliedAtDesc(ApplicationStatus status);

    List<JobApplication> findByDriveIdAndStatusOrderByAppliedAtAsc(Integer driveId, ApplicationStatus status);

    void deleteByStudentId(Integer studentId);
}
