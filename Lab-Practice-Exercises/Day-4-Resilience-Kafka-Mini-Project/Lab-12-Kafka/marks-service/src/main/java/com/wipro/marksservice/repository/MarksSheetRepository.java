package com.wipro.marksservice.repository;

import com.wipro.marksservice.entity.MarksSheet;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MarksSheetRepository extends JpaRepository<MarksSheet, Integer> {
}
