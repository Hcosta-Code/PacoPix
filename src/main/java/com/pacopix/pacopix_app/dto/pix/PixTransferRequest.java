package com.pacopix.pacopix_app.dto.pix;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class PixTransferRequest {
    private Long sourceAccountId;
    private String destinationKey;
    private BigDecimal amount;
    private Double latitude;
    private Double longitude;
    private String locationDescription;
}
