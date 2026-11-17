package com.pacopix.pacopix_app.dto.pix;

import com.pacopix.pacopix_app.entity.PixScheduledTransaction;
import com.pacopix.pacopix_app.enums.PixScheduledStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PixScheduledResponse(
        Long id,
        BigDecimal amount,
        String description,
        LocalDateTime scheduledDateTime,
        LocalDateTime createdAt,
        LocalDateTime executedAt,
        PixScheduledStatus status,
        String failureReason,
        String destinationKey,
        Long sourceAccountId,
        String sourceAccountNumber,
        Long destinationAccountId,
        String destinationAccountNumber,
        Long pixTransactionId
) {
    public static PixScheduledResponse fromEntity(PixScheduledTransaction entity) {
        return new PixScheduledResponse(
                entity.getId(),
                entity.getAmount(),
                entity.getDescription(),
                entity.getScheduledDateTime(),
                entity.getCreatedAt(),
                entity.getExecutedAt(),
                entity.getStatus(),
                entity.getFailureReason(),
                entity.getDestinationKey(),
                entity.getSourceAccount() != null ? entity.getSourceAccount().getId() : null,
                entity.getSourceAccount() != null ? entity.getSourceAccount().getAccountNumber() : null,
                entity.getDestinationAccount() != null ? entity.getDestinationAccount().getId() : null,
                entity.getDestinationAccount() != null ? entity.getDestinationAccount().getAccountNumber() : null,
                entity.getPixTransaction() != null ? entity.getPixTransaction().getId() : null
        );
    }
}
