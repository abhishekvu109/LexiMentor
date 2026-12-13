package com.abhi.saarthi.wealth.dto.dashboard;

import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectionPoint {
    private int year;
    private LocalDate date;
    private BigDecimal projectedAssets;
    private BigDecimal projectedLiabilities;
    private BigDecimal projectedNetWorth;
    private BigDecimal cumulativeContributions;
}
