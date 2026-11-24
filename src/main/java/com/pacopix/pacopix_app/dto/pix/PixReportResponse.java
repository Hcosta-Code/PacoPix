package com.pacopix.pacopix_app.dto.pix;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PixReportResponse(
        LocalDate startDate,
        LocalDate endDate,
        BigDecimal totalMoved,
        BigDecimal totalSent,
        BigDecimal totalReceived,
        BigDecimal netBalance,
        long sentTransactions,
        long receivedTransactions,
        long totalTransactions
) {
}
