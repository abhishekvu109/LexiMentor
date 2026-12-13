package com.abhi.saarthi.wealth.dto.dashboard;

import com.abhi.saarthi.wealth.constants.AssetClass;
import java.math.BigDecimal;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AllocationSlice {
    private AssetClass assetClass;
    private BigDecimal amount;
    /** Share of total assets. */
    private Double percentOfTotal;
    /** Share of the core financial portfolio (equity + debt + gold); null for other classes. */
    private Double percentOfPortfolio;
    private Double targetPercent;
    /** percentOfPortfolio - targetPercent. Positive = overweight. */
    private Double driftPercent;
}
