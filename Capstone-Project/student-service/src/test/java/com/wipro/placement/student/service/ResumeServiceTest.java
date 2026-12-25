package com.wipro.placement.student.service;

import com.wipro.placement.student.dto.ResumeView;
import com.wipro.placement.student.entity.Resume;
import com.wipro.placement.student.repository.ResumeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ResumeServiceTest {

    private static final byte[] PDF = "%PDF-1.4 a tiny test pdf".getBytes(StandardCharsets.US_ASCII);

    @Mock
    private ResumeRepository repository;

    @InjectMocks
    private ResumeService service;

    private MockMultipartFile file(String name, byte[] content) {
        return new MockMultipartFile("file", name, "application/pdf", content);
    }

    private String reason(Runnable r) {
        return assertThrows(ResponseStatusException.class, r::run).getReason();
    }

    @Test
    void firstUpload_becomesDefault_andTitleComesFromTheFileName() {
        when(repository.countByStudentId(5)).thenReturn(0L);
        when(repository.save(any(Resume.class))).thenAnswer(i -> {
            Resume r = i.getArgument(0);
            r.setResumeId(1);
            return r;
        });

        ResumeView v = service.upload(5, " ", file("C:\\docs\\Ravi Java Resume.PDF", PDF));

        assertEquals("Ravi Java Resume", v.title());
        assertEquals("Ravi Java Resume.PDF", v.fileName());
        assertTrue(v.defaultResume());
        assertEquals(PDF.length, v.sizeBytes());
    }

    @Test
    void secondUpload_isNotDefault() {
        when(repository.countByStudentId(5)).thenReturn(1L);
        when(repository.save(any(Resume.class))).thenAnswer(i -> i.getArgument(0));

        ResumeView v = service.upload(5, "Data resume", file("data.pdf", PDF));

        assertEquals("Data resume", v.title());
        assertFalse(v.defaultResume());
    }

    @Test
    void rejects_notPdf_tooLarge_empty_andSixthResume() {
        assertEquals("Only PDF resumes are accepted",
                reason(() -> service.upload(5, null, file("cv.pdf", "MZ not a pdf".getBytes()))));
        assertEquals("The resume must be at most 2 MB",
                reason(() -> service.upload(5, null, file("cv.pdf", new byte[ResumeService.MAX_BYTES + 1]))));
        assertEquals("Choose a PDF file to upload", reason(() -> service.upload(5, null, file("cv.pdf", new byte[0]))));

        when(repository.countByStudentId(5)).thenReturn(5L);
        assertEquals("You can keep at most 5 resumes. Delete one first.",
                reason(() -> service.upload(5, null, file("cv.pdf", PDF))));
        verify(repository, never()).save(any());
    }

    @Test
    void deletingTheDefault_makesTheNewestRemainingOneDefault() {
        Resume r = new Resume(5, "Old", "old.pdf", PDF);
        r.setResumeId(1);
        r.setDefaultResume(true);
        when(repository.findByResumeIdAndStudentId(1, 5)).thenReturn(Optional.of(r));
        when(repository.findViews(5)).thenReturn(List.of(
                new ResumeView(2, 5, "New", "new.pdf", 10, false, LocalDateTime.now())));

        service.delete(5, 1);

        verify(repository).delete(r);
        verify(repository).makeDefault(2, 5);
    }

    @Test
    void anotherStudentsResume_404() {
        when(repository.findByResumeIdAndStudentId(1, 6)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.file(6, 1));

        assertEquals(404, ex.getStatusCode().value());
    }

    @Test
    void cleanFileName_removesFoldersAndOddCharacters() {
        assertEquals("my_cv_.pdf", ResumeService.cleanFileName("../../etc/my<cv>"));
        assertEquals("resume.pdf", ResumeService.cleanFileName(null));
    }

    @Test
    void makeDefault_checksOwnership() {
        when(repository.findView(1, 5)).thenReturn(Optional.of(
                new ResumeView(1, 5, "Java", "java.pdf", 10, true, LocalDateTime.now())));

        assertTrue(service.makeDefault(5, 1).defaultResume());
        ArgumentCaptor<Integer> id = ArgumentCaptor.forClass(Integer.class);
        verify(repository).makeDefault(id.capture(), any());
        assertEquals(1, id.getValue());
    }
}
