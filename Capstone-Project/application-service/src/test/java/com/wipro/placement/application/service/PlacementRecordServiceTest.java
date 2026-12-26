package com.wipro.placement.application.service;

import com.wipro.placement.application.entity.PlacementRecord;
import com.wipro.placement.application.event.StudentRegisteredEvent;
import com.wipro.placement.application.entity.JobApplication;
import com.wipro.placement.application.repository.ApplicationHistoryRepository;
import com.wipro.placement.application.repository.ApplicationRepository;
import com.wipro.placement.application.repository.PlacementRecordRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Kafka consumer logic
@ExtendWith(MockitoExtension.class)
class PlacementRecordServiceTest {

    @Mock
    private PlacementRecordRepository repository;

    @Mock
    private ApplicationRepository applicationRepository;

    @Mock
    private ApplicationHistoryRepository historyRepository;

    @InjectMocks
    private PlacementRecordService service;

    private final StudentRegisteredEvent event = new StudentRegisteredEvent(5, "Ravi Kumar", "2300032442", "CSE", 2027,
            LocalDateTime.now());

    @Test
    void registered_createsRecord() {
        when(repository.findByStudentId(5)).thenReturn(Optional.empty());

        service.onRegistered(event);

        verify(repository).save(any(PlacementRecord.class));
    }

    @Test
    void sameEventTwice_doesNothingTheSecondTime() {
        when(repository.findByStudentId(5)).thenReturn(Optional.of(new PlacementRecord()));

        service.onRegistered(event);

        verify(repository, never()).save(any());
    }

    @Test
    void deleted_removesApplicationsHistoryAndRecord() {
        JobApplication a = new JobApplication();
        a.setApplicationId(40);
        when(applicationRepository.findByStudentIdOrderByAppliedAtDesc(5)).thenReturn(java.util.List.of(a));

        service.onDeleted(5);

        verify(historyRepository).deleteByApplicationIds(java.util.List.of(40));
        verify(applicationRepository).deleteByStudentId(5);
        verify(repository).deleteByStudentId(5);
    }
}
