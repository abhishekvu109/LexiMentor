package com.abhi.saarthi.wealth.dto.dashboard;

import java.math.BigDecimal;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BreakdownItem {
    private String label;
    private BigDecimal amount;
    private Double percent;
    private Integer count;
}
