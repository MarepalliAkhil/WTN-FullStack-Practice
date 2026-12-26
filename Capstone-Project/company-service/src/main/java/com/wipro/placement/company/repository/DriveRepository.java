package com.wipro.placement.company.repository;

import com.wipro.placement.company.entity.Branch;
import com.wipro.placement.company.entity.Drive;
import com.wipro.placement.company.entity.DriveStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface DriveRepository extends JpaRepository<Drive, Integer> {

    List<Drive> findAllByOrderByLastDateToApplyDesc();

    List<Drive> findByStatusOrderByLastDateToApplyAsc(DriveStatus status);

    List<Drive> findByCompanyCompanyIdOrderByLastDateToApplyDesc(Integer companyId);

    boolean existsByCompanyCompanyId(Integer companyId);

    List<Drive> findByStatusAndLastDateToApplyBefore(DriveStatus status, LocalDate date);

    // Open drives a student with these details can apply to (JPQL with MEMBER OF on the branch collection)
    @Query("""
            select d from Drive d
            where d.status = com.wipro.placement.company.entity.DriveStatus.OPEN
              and d.lastDateToApply >= :today
              and :branch member of d.branches
              and d.minCgpa <= :cgpa
              and d.maxBacklogs >= :backlogs
              and d.graduationYear = :graduationYear
            order by d.lastDateToApply asc""")
    List<Drive> findEligible(@Param("branch") Branch branch, @Param("cgpa") double cgpa,
                             @Param("backlogs") int backlogs, @Param("graduationYear") int graduationYear,
                             @Param("today") LocalDate today);
}
