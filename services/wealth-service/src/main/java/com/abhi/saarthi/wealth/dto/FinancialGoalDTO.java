package com.abhi.saarthi.wealth.dto;

import com.abhi.saarthi.wealth.constants.GoalPriority;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FinancialGoalDTO implements WealthDTO {
    private String refId;
    private String uuid;
    private String status;
    private String username;
    private String name;
    /** In today's money. */
    private BigDecimal targetAmount;
    private LocalDate targetDate;
    private GoalPriority priority;
    private Double inflationPercent;
    private Double expectedReturnPercent;
    private String notes;
}
