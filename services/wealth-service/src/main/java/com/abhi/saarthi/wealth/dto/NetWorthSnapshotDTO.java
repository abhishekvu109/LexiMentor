package com.abhi.saarthi.wealth.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NetWorthSnapshotDTO {
    private String refId;
    private String username;
    private LocalDate snapshotDate;
    private BigDecimal totalAssets;
    private BigDecimal totalLiabilities;
    private BigDecimal netWorth;
    private BigDecimal totalInvested;
    private BigDecimal equity;
    private BigDecimal debt;
    private BigDecimal gold;
    private BigDecimal cash;
    private BigDecimal realEstate;
    private BigDecimal alternative;
}
