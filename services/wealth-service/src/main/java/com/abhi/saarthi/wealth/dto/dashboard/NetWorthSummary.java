package com.abhi.saarthi.wealth.dto.dashboard;

import java.math.BigDecimal;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NetWorthSummary {
    private BigDecimal totalAssets;
    private BigDecimal totalLiabilities;
    private BigDecimal netWorth;
    private BigDecimal totalInvested;
    private BigDecimal unrealizedGain;
    private Double unrealizedGainPercent;
    /** Recurring take-home income normalised per month. */
    private BigDecimal monthlyIncome;
    private BigDecimal monthlyExpenses;
    private BigDecimal monthlyEmi;
    /** SIPs, RDs, EPF/VPF already flowing into assets each month. */
    private BigDecimal monthlyCommittedInvestments;
    /** income - expenses - EMIs - committed investments: the money still looking for a home. */
    private BigDecimal monthlyInvestableSurplus;
    /** (income - expenses - EMIs) / income. */
    private Double savingsRatePercent;
    private BigDecimal netWorthChangeSinceLastSnapshot;
    private java.time.LocalDate lastSnapshotDate;
}
