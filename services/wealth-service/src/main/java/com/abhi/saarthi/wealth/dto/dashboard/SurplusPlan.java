package com.abhi.saarthi.wealth.dto.dashboard;

import java.math.BigDecimal;
import java.util.List;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SurplusPlan {
    private BigDecimal monthlyInvestableSurplus;
    private List<SurplusAllocation> allocations;
}
