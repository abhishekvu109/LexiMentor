package com.abhi.saarthi.wealth.dto;

import com.abhi.saarthi.wealth.constants.RiskAppetite;
import lombok.*;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InvestorProfileDTO {
    private String refId;
    private String username;
    private Integer birthYear;
    private RiskAppetite riskAppetite;
    private BigDecimal monthlyExpenses;
    private Integer emergencyFundMonths;
    private Integer dependents;
    private Double targetEquityPercent;
    private Double targetDebtPercent;
    private Double targetGoldPercent;
}
