package com.wipro.placement.student.repository;

import com.wipro.placement.student.entity.MailLog;
import com.wipro.placement.student.entity.MailStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface MailLogRepository extends JpaRepository<MailLog, Integer> {

    List<MailLog> findAllByOrderByMailIdDesc(Pageable page);

    List<MailLog> findByToAddressIgnoreCaseOrderByMailIdDesc(String toAddress, Pageable page);

    List<MailLog> findByCampaignIdOrderByMailIdDesc(Integer campaignId);

    // how many mails of each campaign ended in each status
    @Query("select m.campaignId, m.status, count(m) from MailLog m where m.campaignId in :ids "
            + "group by m.campaignId, m.status")
    List<Object[]> countByCampaign(List<Integer> ids);

    long countByStatus(MailStatus status);
}
