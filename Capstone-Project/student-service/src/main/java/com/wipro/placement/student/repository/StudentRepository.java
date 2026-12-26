package com.wipro.placement.student.repository;

import com.wipro.placement.student.entity.Branch;
import com.wipro.placement.student.entity.Student;
import com.wipro.placement.student.entity.VerificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface StudentRepository extends JpaRepository<Student, Integer> {

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByRollNumberIgnoreCase(String rollNumber);

    long countByVerificationStatus(VerificationStatus status);

    // optional filters: a null parameter means "any"
    @Query("""
            select s from Student s
            where (:branch is null or s.branch = :branch)
              and (:status is null or s.verificationStatus = :status)
            order by s.rollNumber""")
    List<Student> search(@Param("branch") Branch branch, @Param("status") VerificationStatus status);

    // verified students who meet a drive's eligibility rules (used for drive notifications)
    List<Student> findByVerificationStatusAndBranchInAndCgpaGreaterThanEqualAndBacklogsLessThanEqualAndGraduationYear(
            VerificationStatus status, Collection<Branch> branches, Double minCgpa, Integer maxBacklogs,
            Integer graduationYear);

    // the students an ADMIN e-mail goes to; allBranches=true ignores the branch list
    @Query("""
            select s from Student s
            where (:status is null or s.verificationStatus = :status)
              and (:allBranches = true or s.branch in :branches)
              and (:year is null or s.graduationYear = :year)
            order by s.rollNumber""")
    List<Student> forMail(@Param("status") VerificationStatus status, @Param("allBranches") boolean allBranches,
                          @Param("branches") Collection<Branch> branches, @Param("year") Integer year);

    // demo students (the large demo data uses @example.com addresses) that have no login yet
    @Query("select s from Student s where lower(s.email) like '%@example.com' "
            + "and not exists (select u from AppUser u where u.studentId = s.studentId) order by s.studentId")
    List<Student> demoStudentsWithoutLogin();
}
