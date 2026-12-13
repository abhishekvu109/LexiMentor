package com.abhi.saarthi.wealth.dto;

import com.abhi.saarthi.wealth.constants.Currency;
import com.abhi.saarthi.wealth.constants.Frequency;
import com.abhi.saarthi.wealth.constants.IncomeType;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IncomeSourceDTO implements WealthDTO {
    private String refId;
    private String uuid;
    private String status;
    private String username;
    private String name;
    private IncomeType incomeType;
    private BigDecimal amount;
    private Frequency frequency;
    private Boolean postTax;
    private Double expectedAnnualGrowthPercent;
    private LocalDate startDate;
    private LocalDate endDate;
    private Currency currency;
    private String notes;

    /** Read-only: amount normalised to a month (0 for one-time income). */
    private BigDecimal monthlyEquivalent;
}
