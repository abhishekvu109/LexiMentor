package com.abhi.saarthi.wealth.dto.dashboard;

import java.math.BigDecimal;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SurplusAllocation {
    private String purpose;
    private BigDecimal monthlyAmount;
    private Double percent;
    private String instruments;
    private String reason;
}
