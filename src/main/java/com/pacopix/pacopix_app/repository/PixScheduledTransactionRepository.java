package com.pacopix.pacopix_app.repository;

import com.pacopix.pacopix_app.entity.PixScheduledTransaction;
import com.pacopix.pacopix_app.enums.PixScheduledStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PixScheduledTransactionRepository extends JpaRepository<PixScheduledTransaction, Long> {

    List<PixScheduledTransaction> findBySourceAccount_IdOrderByScheduledDateTimeDesc(Long sourceAccountId);

    List<PixScheduledTransaction> findByStatusAndScheduledDateTimeLessThanEqual(PixScheduledStatus status, LocalDateTime dateTime);

    Optional<PixScheduledTransaction> findByIdAndSourceAccount_Id(Long id, Long sourceAccountId);
}
