package com.wipro.placement.application.repository;

import com.wipro.placement.application.entity.ApplicationHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface ApplicationHistoryRepository extends JpaRepository<ApplicationHistory, Integer> {

    List<ApplicationHistory> findByApplicationIdOrderByChangedAtAscHistoryIdAsc(Integer applicationId);

    List<ApplicationHistory> findByApplicationIdInOrderByChangedAtAscHistoryIdAsc(Collection<Integer> applicationIds);

    @Modifying
    @Query("delete from ApplicationHistory h where h.applicationId in :ids")
    int deleteByApplicationIds(@Param("ids") Collection<Integer> ids);
}
