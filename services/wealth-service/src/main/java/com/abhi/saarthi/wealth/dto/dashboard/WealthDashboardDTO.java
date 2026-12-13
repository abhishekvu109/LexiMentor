package com.abhi.saarthi.wealth.dto.dashboard;

import com.abhi.saarthi.wealth.dto.NetWorthSnapshotDTO;
import java.time.LocalDate;
import java.util.List;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WealthDashboardDTO {
    private String username;
    private LocalDate asOf;
    private NetWorthSummary summary;
    private TargetAllocation targetAllocation;
    /** Donut / treemap: money by economic exposure. */
    private List<AllocationSlice> allocation;
    private List<BreakdownItem> byAssetType;
    private List<BreakdownItem> byInstitution;
    private List<BreakdownItem> liquidityLadder;
    private EmergencyFundStatus emergencyFund;
    private List<MaturityItem> upcomingMaturities;
    private List<GoalProgress> goals;
    private List<RebalanceAction> rebalance;
    private SurplusPlan surplusPlan;
    private List<Recommendation> recommendations;
    private List<NetWorthSnapshotDTO> netWorthTrend;
    private List<ProjectionPoint> projection;
    private String disclaimer;
}
