package com.wipro.placement.student.service;

import com.wipro.placement.student.dto.ResumeView;
import com.wipro.placement.student.entity.Resume;
import com.wipro.placement.student.exception.Errors;
import com.wipro.placement.student.repository.ResumeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

// The resumes of a student: upload (PDF, at most 2 MB, at most 5 per student), list, default, delete, download
@Service
public class ResumeService {

    public static final int MAX_RESUMES = 5;
    public static final int MAX_BYTES = 2 * 1024 * 1024;
    private static final byte[] PDF_START = {'%', 'P', 'D', 'F', '-'};

    private final ResumeRepository repository;

    public ResumeService(ResumeRepository repository) {
        this.repository = repository;
    }

    public List<ResumeView> list(Integer studentId) {
        return repository.findViews(studentId);
    }

    public ResumeView get(Integer studentId, Integer resumeId) {
        return repository.findView(resumeId, studentId)
                .orElseThrow(() -> Errors.notFound("Resume not found with id " + resumeId));
    }

    @Transactional
    public ResumeView upload(Integer studentId, String title, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw Errors.badRequest("Choose a PDF file to upload");
        }
        if (file.getSize() > MAX_BYTES) {
            throw Errors.badRequest("The resume must be at most 2 MB");
        }
        byte[] data;
        try {
            data = file.getBytes();
        } catch (IOException e) {
            throw Errors.badRequest("The file could not be read");
        }
        if (data.length < PDF_START.length || !Arrays.equals(Arrays.copyOf(data, PDF_START.length), PDF_START)) {
            throw Errors.badRequest("Only PDF resumes are accepted");
        }
        long count = repository.countByStudentId(studentId);
        if (count >= MAX_RESUMES) {
            throw Errors.badRequest("You can keep at most " + MAX_RESUMES + " resumes. Delete one first.");
        }
        String fileName = cleanFileName(file.getOriginalFilename());
        String name = title == null || title.isBlank() ? fileName.replaceFirst("(?i)\\.pdf$", "") : title.trim();
        if (name.length() > 60) {
            throw Errors.badRequest("The resume name must be at most 60 characters");
        }
        Resume resume = new Resume(studentId, name, fileName, data);
        resume.setDefaultResume(count == 0); // the first resume becomes the default
        Resume saved = repository.save(resume);
        return view(saved);
    }

    @Transactional
    public ResumeView makeDefault(Integer studentId, Integer resumeId) {
        get(studentId, resumeId);
        repository.makeDefault(resumeId, studentId);
        return get(studentId, resumeId);
    }

    // Deleting the default resume makes the newest remaining one the default.
    // Applications already sent keep the resume title they were sent with.
    @Transactional
    public void delete(Integer studentId, Integer resumeId) {
        Resume resume = repository.findByResumeIdAndStudentId(resumeId, studentId)
                .orElseThrow(() -> Errors.notFound("Resume not found with id " + resumeId));
        boolean wasDefault = resume.isDefaultResume();
        repository.delete(resume);
        repository.flush();
        if (wasDefault) {
            repository.findViews(studentId).stream().findFirst()
                    .ifPresent(r -> repository.makeDefault(r.resumeId(), studentId));
        }
    }

    @Transactional(readOnly = true)
    public Resume file(Integer studentId, Integer resumeId) {
        Resume resume = repository.findByResumeIdAndStudentId(resumeId, studentId)
                .orElseThrow(() -> Errors.notFound("Resume not found with id " + resumeId));
        resume.getData(); // load the PDF bytes inside the transaction
        return resume;
    }

    static String cleanFileName(String original) {
        String name = original == null ? "resume.pdf" : original.replace('\\', '/');
        name = name.substring(name.lastIndexOf('/') + 1).replaceAll("[^A-Za-z0-9._ -]", "_").trim();
        if (name.isBlank()) {
            name = "resume.pdf";
        }
        if (!name.toLowerCase().endsWith(".pdf")) {
            name += ".pdf";
        }
        return name.length() > 150 ? name.substring(name.length() - 150) : name;
    }

    private static ResumeView view(Resume r) {
        return new ResumeView(r.getResumeId(), r.getStudentId(), r.getTitle(), r.getFileName(), r.getSizeBytes(),
                r.isDefaultResume(), r.getUploadedAt());
    }
}
