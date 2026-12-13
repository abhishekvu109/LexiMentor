package com.abhi.saarthi.wealth.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Lightweight "mark to market" update: refresh a balance or NAV without resending the whole asset.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ValuationUpdateDTO {
    private String refId;
    private BigDecimal currentValue;
    private Double unitPrice;
    private Double units;
    /** Optional: add to cost basis (e.g. this month's SIP instalment). */
    private BigDecimal additionalInvestment;
    private LocalDate valuationDate;
}
