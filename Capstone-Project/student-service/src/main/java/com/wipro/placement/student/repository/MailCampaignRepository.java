package com.wipro.placement.student.repository;

import com.wipro.placement.student.entity.MailCampaign;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MailCampaignRepository extends JpaRepository<MailCampaign, Integer> {

    List<MailCampaign> findTop50ByOrderByCampaignIdDesc();
}
