package com.abhi.saarthi.wealth.dto.dashboard;


import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TargetAllocation {
    private Double equityPercent;
    private Double debtPercent;
    private Double goldPercent;
    /** How the target was derived, for display. */
    private String basis;
}
