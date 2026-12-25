package com.wipro.placement.student.repository;

import com.wipro.placement.student.dto.ResumeView;
import com.wipro.placement.student.entity.Resume;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ResumeRepository extends JpaRepository<Resume, Integer> {

    // the list without the PDF bytes (a JPQL constructor expression), newest first
    @Query("""
            select new com.wipro.placement.student.dto.ResumeView(r.resumeId, r.studentId, r.title, r.fileName,
                   r.sizeBytes, r.defaultResume, r.uploadedAt)
            from Resume r where r.studentId = :studentId order by r.defaultResume desc, r.uploadedAt desc, r.resumeId desc""")
    List<ResumeView> findViews(@Param("studentId") Integer studentId);

    @Query("""
            select new com.wipro.placement.student.dto.ResumeView(r.resumeId, r.studentId, r.title, r.fileName,
                   r.sizeBytes, r.defaultResume, r.uploadedAt)
            from Resume r where r.resumeId = :resumeId and r.studentId = :studentId""")
    Optional<ResumeView> findView(@Param("resumeId") Integer resumeId, @Param("studentId") Integer studentId);

    Optional<Resume> findByResumeIdAndStudentId(Integer resumeId, Integer studentId);

    long countByStudentId(Integer studentId);

    @Modifying
    @Query("""
            update Resume r set r.defaultResume = case when r.resumeId = :resumeId then true else false end
            where r.studentId = :studentId""")
    int makeDefault(@Param("resumeId") Integer resumeId, @Param("studentId") Integer studentId);

    @Modifying
    @Query("delete from Resume r where r.studentId = :studentId")
    int deleteByStudentId(@Param("studentId") Integer studentId);
}
