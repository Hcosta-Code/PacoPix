package com.pacopix.pacopix_app.repository;

import com.pacopix.pacopix_app.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByAccountIdOrderByCreatedAtDesc(Long accountId);
}