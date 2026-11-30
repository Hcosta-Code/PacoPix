
package com.pacopix.pacopix_app.repository;

import com.pacopix.pacopix_app.entity.ActivityHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ActivityHistoryRepository extends JpaRepository<ActivityHistory, Long> {

    List<ActivityHistory> findByUserIdOrderByCreatedAtDesc(Long userId);
}