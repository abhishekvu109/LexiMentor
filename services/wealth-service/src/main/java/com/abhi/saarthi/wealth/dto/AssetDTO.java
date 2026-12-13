package com.abhi.saarthi.wealth.dto;

import com.abhi.saarthi.wealth.constants.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssetDTO implements WealthDTO {
    private String refId;
    private String uuid;
    private String status;
    private String username;
    private String name;
    private AssetType assetType;
    private MutualFundCategory mutualFundCategory;
    private String institution;
    private BigDecimal investedAmount;
    private BigDecimal currentValue;
    private LocalDate valuationDate;
    private Double units;
    private Double unitPrice;
    private Double interestRate;
    private CompoundingFrequency compounding;
    private LocalDate startDate;
    private LocalDate maturityDate;
    private BigDecimal monthlyContribution;
    private Double equityPercent;
    private String goalRefId;
    private Currency currency;
    private String notes;

    // ---- Read-only, computed by the valuation engine ----
    /** Value used everywhere in analytics (see Asset javadoc for resolution order). */
    private BigDecimal effectiveValue;
    private BigDecimal unrealizedGain;
    private Double unrealizedGainPercent;
    private LiquidityBucket liquidity;
    private Map<AssetClass, Double> exposure;
    private BigDecimal maturityValue;
    private Long daysToMaturity;
}
