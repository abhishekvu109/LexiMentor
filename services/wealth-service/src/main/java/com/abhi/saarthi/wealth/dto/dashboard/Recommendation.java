package com.abhi.saarthi.wealth.dto.dashboard;

import com.abhi.saarthi.wealth.constants.Severity;
import java.math.BigDecimal;
import java.util.List;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Recommendation {
    private String code;
    private Severity severity;
    private String title;
    private String message;
    private BigDecimal suggestedAmount;
    private List<String> suggestedInstruments;
    /** refIds of the assets/liabilities/goals this is about. */
    private List<String> relatedRefIds;
}
