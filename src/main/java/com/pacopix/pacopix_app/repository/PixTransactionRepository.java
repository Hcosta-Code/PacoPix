package com.pacopix.pacopix_app.repository;

import com.pacopix.pacopix_app.entity.PixTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.time.LocalDateTime;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

@Repository
public interface PixTransactionRepository extends JpaRepository<PixTransaction,Long> {
    List<PixTransaction>findBySourceAccount_IdOrDestinationAccount_IdOrderByCreatedAtDesc (Long sourceAccountId, Long destinationAccountId);

    List<PixTransaction> findBySourceAccount_IdAndCreatedAtGreaterThanEqualAndCreatedAtLessThan(
            Long sourceAccountId,
            LocalDateTime start,
            LocalDateTime end
    );

    List<PixTransaction> findByCreatedAtBetween(LocalDateTime dataInicio, LocalDateTime dataFim);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM PixTransaction t WHERE t.id = :id")
    Optional<PixTransaction> findByIdForUpdate(@Param("id") Long id);
}
