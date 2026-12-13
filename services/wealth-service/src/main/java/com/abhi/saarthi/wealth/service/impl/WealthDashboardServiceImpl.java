package com.abhi.saarthi.wealth.service.impl;

import com.abhi.saarthi.wealth.constants.AssetType;
import com.abhi.saarthi.wealth.dto.dashboard.*;
import com.abhi.saarthi.wealth.exceptions.entities.InvalidDTOException;
import com.abhi.saarthi.wealth.repository.NetWorthSnapshotRepository;
import com.abhi.saarthi.wealth.service.SnapshotService;
import com.abhi.saarthi.wealth.service.WealthDashboardService;
import com.abhi.saarthi.wealth.service.engine.*;
import com.abhi.saarthi.wealth.util.Money;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WealthDashboardServiceImpl implements WealthDashboardService {

    static final String DISCLAIMER = "Rule-based estimates from the data you entered and the assumptions in "
            + "wealth.advisor.*. Not investment, tax or legal advice; returns are not guaranteed.";
    private static final int MATURITY_WINDOW_DAYS = 365;

    private final WealthContextBuilder contextBuilder;
    private final AllocationEngine allocationEngine;
    private final RecommendationEngine recommendationEngine;
    private final SurplusPlanner surplusPlanner;
    private final ProjectionEngine projectionEngine;
    private final ValuationEngine valuationEngine;
    private final SnapshotService snapshotService;
    private final NetWorthSnapshotRepository snapshotRepository;
    private final Clock clock;

    @Override
    @Transactional(readOnly = true)
    public WealthDashboardDTO dashboard(String username, int projectionYears) {
        WealthContext ctx = context(username);
        return WealthDashboardDTO.builder()
                .username(username)
                .asOf(ctx.getToday())
                .summary(summary(ctx))
                .targetAllocation(ctx.getTarget())
                .allocation(allocationEngine.slices(ctx))
                .byAssetType(breakdown(ctx, v -> v.asset().getAssetType().name()))
                .byInstitution(breakdown(ctx, v -> StringUtils.defaultIfBlank(v.asset().getInstitution(), "Unspecified")))
                .liquidityLadder(breakdown(ctx, v -> v.liquidity().name()))
                .emergencyFund(ctx.getEmergencyFund())
                .upcomingMaturities(maturities(ctx))
                .goals(ctx.getGoalProgress())
                .rebalance(allocationEngine.rebalance(ctx))
                .surplusPlan(surplusPlanner.plan(ctx))
                .recommendations(recommendationEngine.evaluate(ctx))
                .netWorthTrend(snapshotService.history(username, ctx.getToday().minusYears(5), ctx.getToday()))
                .projection(projectionEngine.project(ctx, projectionYears))
                .disclaimer(DISCLAIMER)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Recommendation> recommendations(String username) {
        return recommendationEngine.evaluate(context(username));
    }

    @Override
    @Transactional(readOnly = true)
    public SurplusPlan surplusPlan(String username) {
        return surplusPlanner.plan(context(username));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectionPoint> projection(String username, int years) {
        return projectionEngine.project(context(username), years);
    }

    private WealthContext context(String username) {
        if (StringUtils.isBlank(username)) {
            throw new InvalidDTOException("username is required.");
        }
        return contextBuilder.build(username.trim(), LocalDate.now(clock));
    }

    private NetWorthSummary summary(WealthContext ctx) {
        double invested = ctx.getTotalInvested();
        double gain = ctx.getTotalAssets() - invested;
        var previous = snapshotRepository.findFirstByUsernameAndSnapshotDateBeforeOrderBySnapshotDateDesc(ctx.getUsername(), ctx.getToday());
        return NetWorthSummary.builder()
                .totalAssets(Money.of(ctx.getTotalAssets()))
                .totalLiabilities(Money.of(ctx.getTotalLiabilities()))
                .netWorth(Money.of(ctx.netWorth()))
                .totalInvested(Money.of(invested))
                .unrealizedGain(Money.of(gain))
                .unrealizedGainPercent(invested == 0 ? null : Money.pct(gain, invested))
                .monthlyIncome(Money.of(ctx.getMonthlyIncome()))
                .monthlyExpenses(ctx.expensesKnown() ? Money.of(ctx.getMonthlyExpenses()) : null)
                .monthlyEmi(Money.of(ctx.getMonthlyEmi()))
                .monthlyCommittedInvestments(Money.of(ctx.getMonthlyCommittedInvestments()))
                .monthlyInvestableSurplus(Money.of(ctx.investableSurplus()))
                .savingsRatePercent(ctx.getMonthlyIncome() > 0 && ctx.expensesKnown()
                        ? Money.pct(ctx.monthlySavings(), ctx.getMonthlyIncome()) : null)
                .lastSnapshotDate(previous.map(s -> s.getSnapshotDate()).orElse(null))
                .netWorthChangeSinceLastSnapshot(previous.map(s -> Money.of(ctx.netWorth() - Money.d(s.getNetWorth()))).orElse(null))
                .build();
    }

    private List<BreakdownItem> breakdown(WealthContext ctx, Function<AssetView, String> key) {
        Map<String, List<AssetView>> groups = ctx.getAssets().stream().collect(Collectors.groupingBy(key));
        return groups.entrySet().stream()
                .map(e -> {
                    double amount = e.getValue().stream().mapToDouble(AssetView::value).sum();
                    return BreakdownItem.builder().label(e.getKey()).amount(Money.of(amount))
                            .percent(Money.pct(amount, ctx.getTotalAssets())).count(e.getValue().size()).build();
                })
                .sorted(Comparator.comparing(BreakdownItem::getAmount).reversed())
                .toList();
    }

    private List<MaturityItem> maturities(WealthContext ctx) {
        return ctx.getAssets().stream()
                .filter(v -> v.asset().getMaturityDate() != null)
                .filter(v -> {
                    long days = ChronoUnit.DAYS.between(ctx.getToday(), v.asset().getMaturityDate());
                    return days >= 0 && days <= MATURITY_WINDOW_DAYS;
                })
                .sorted(Comparator.comparing(v -> v.asset().getMaturityDate()))
                .map(v -> {
                    Double maturity = valuationEngine.maturityValue(v.asset());
                    return MaturityItem.builder()
                            .refId(v.refId())
                            .name(v.asset().getName())
                            .institution(v.asset().getInstitution())
                            .assetType(v.asset().getAssetType())
                            .maturityDate(v.asset().getMaturityDate())
                            .daysToMaturity(ChronoUnit.DAYS.between(ctx.getToday(), v.asset().getMaturityDate()))
                            .maturityValue(Money.of(maturity != null ? maturity : v.value()))
                            .build();
                })
                .toList();
    }
}
