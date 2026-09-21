package com.pacopix.pacopix_app.dto.pix;
import com.pacopix.pacopix_app.enums.TransactionStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import com.pacopix.pacopix_app.entity.PixTransaction;

public record PixTransactionResponse(
        Long id,
        BigDecimal amount,
        LocalDateTime createdAt,
        TransactionStatus status,
        Long sourceAccountId,
        String sourceAccountNumber,
        Long destinationAccountId,
        String destinationAccountNumber) {
            public static PixTransactionResponse fromEntity(PixTransaction transaction) {
                return new PixTransactionResponse (
                    transaction.getId(),
                    transaction.getAmount(),
                    transaction.getCreatedAt(),
                    transaction.getStatus(),
                    transaction.getSourceAccount().getId(),
                    transaction.getSourceAccount().getAccountNumber(),
                    transaction.getDestinationAccount().getId(),
                    transaction.getDestinationAccount().getAccountNumber()
                );
            }
        }
