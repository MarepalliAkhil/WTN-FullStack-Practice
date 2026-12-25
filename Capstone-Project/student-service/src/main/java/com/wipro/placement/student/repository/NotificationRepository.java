package com.wipro.placement.student.repository;

import com.wipro.placement.student.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Integer> {

    List<Notification> findByStudentIdOrderByCreatedAtDescNotificationIdDesc(Integer studentId);

    void deleteByStudentId(Integer studentId);
}
