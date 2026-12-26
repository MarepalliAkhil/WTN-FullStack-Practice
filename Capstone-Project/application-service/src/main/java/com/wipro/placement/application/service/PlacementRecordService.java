package com.wipro.placement.application.service;

import com.wipro.placement.application.entity.PlacementRecord;
import com.wipro.placement.application.event.StudentRegisteredEvent;
import com.wipro.placement.application.event.StudentUpdatedEvent;
import com.wipro.placement.application.entity.JobApplication;
import com.wipro.placement.application.repository.ApplicationHistoryRepository;
import com.wipro.placement.application.repository.ApplicationRepository;
import com.wipro.placement.application.repository.PlacementRecordRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PlacementRecordService {

    private final PlacementRecordRepository repository;
    private final ApplicationRepository applicationRepository;

    private final ApplicationHistoryRepository historyRepository;

    public PlacementRecordService(PlacementRecordRepository repository, ApplicationRepository applicationRepository,
                                  ApplicationHistoryRepository historyRepository) {
        this.repository = repository;
        this.applicationRepository = applicationRepository;
        this.historyRepository = historyRepository;
    }

    public List<PlacementRecord> list(Boolean placed) {
        return placed == null ? repository.findAllByOrderByRollNumberAsc() : repository.findByPlacedOrderByRollNumberAsc(placed);
    }

    // student-registered: create the record once (a repeated event does nothing)
    @Transactional
    public void onRegistered(StudentRegisteredEvent e) {
        if (repository.findByStudentId(e.studentId()).isEmpty()) {
            repository.save(new PlacementRecord(e.studentId(), e.fullName(), e.rollNumber(), e.branch(),
                    e.graduationYear(), e.registeredAt()));
        }
    }

    // student-updated: keep the copied details correct
    @Transactional
    public void onUpdated(StudentUpdatedEvent e) {
        PlacementRecord r = repository.findByStudentId(e.studentId()).orElseGet(() -> new PlacementRecord(
                e.studentId(), e.fullName(), e.rollNumber(), e.branch(), e.graduationYear(), e.updatedAt()));
        r.setStudentName(e.fullName());
        r.setRollNumber(e.rollNumber());
        r.setBranch(e.branch());
        r.setGraduationYear(e.graduationYear());
        repository.save(r);
    }

    // student-deleted: remove the student's applications (with answers and history) and record
    @Transactional
    public void onDeleted(Integer studentId) {
        List<Integer> ids = applicationRepository.findByStudentIdOrderByAppliedAtDesc(studentId).stream()
                .map(JobApplication::getApplicationId).toList();
        if (!ids.isEmpty()) {
            historyRepository.deleteByApplicationIds(ids);
        }
        applicationRepository.deleteByStudentId(studentId);
        repository.deleteByStudentId(studentId);
    }
}
