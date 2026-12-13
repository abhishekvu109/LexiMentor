package com.abhi.saarthi.wealth.dto.dashboard;

import java.math.BigDecimal;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmergencyFundStatus {
    /** Monthly expenses + EMIs. */
    private BigDecimal monthlyNeed;
    private Integer targetMonths;
    private BigDecimal targetAmount;
    /** Savings, cash, FDs/RDs and liquid/overnight funds. */
    private BigDecimal available;
    private Double monthsCovered;
    private BigDecimal gap;
    /** NOT_CONFIGURED, UNDERFUNDED, ADEQUATE, EXCESS */
    private String status;
}
