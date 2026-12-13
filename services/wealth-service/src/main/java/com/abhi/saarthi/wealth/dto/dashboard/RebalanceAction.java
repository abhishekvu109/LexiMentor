package com.abhi.saarthi.wealth.dto.dashboard;

import com.abhi.saarthi.wealth.constants.AssetClass;
import java.math.BigDecimal;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RebalanceAction {
    private AssetClass assetClass;
    private BigDecimal currentAmount;
    private BigDecimal targetAmount;
    /** Positive = add money, negative = trim. */
    private BigDecimal delta;
    private String action;
}
