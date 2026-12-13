package com.abhi.saarthi.wealth.dto.dashboard;

import com.abhi.saarthi.wealth.constants.GoalPriority;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GoalProgress {
    private String refId;
    private String name;
    private GoalPriority priority;
    private LocalDate targetDate;
    private Double yearsLeft;
    private BigDecimal targetInTodaysMoney;
    private BigDecimal inflatedTarget;
    private BigDecimal currentCorpus;
    private BigDecimal currentMonthlyContribution;
    /** Where the corpus lands if current contributions continue at the assumed return. */
    private BigDecimal projectedCorpus;
    private Double progressPercent;
    private Double assumedReturnPercent;
    /** Total monthly investment needed from today to hit the inflated target. */
    private BigDecimal requiredMonthlyInvestment;
    /** requiredMonthlyInvestment - currentMonthlyContribution (0 if on track). */
    private BigDecimal additionalMonthlyNeeded;
    private Boolean onTrack;
    private String suggestedInstruments;
}
