package com.wipro.placement.application.repository;

import com.wipro.placement.application.entity.PlacementRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PlacementRecordRepository extends JpaRepository<PlacementRecord, Integer> {

    Optional<PlacementRecord> findByStudentId(Integer studentId);

    List<PlacementRecord> findAllByOrderByRollNumberAsc();

    List<PlacementRecord> findByPlacedOrderByRollNumberAsc(boolean placed);

    void deleteByStudentId(Integer studentId);
}
