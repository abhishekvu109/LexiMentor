package com.abhi.saarthi.wealth.service.engine;

import com.abhi.saarthi.wealth.config.WealthProperties;
import com.abhi.saarthi.wealth.constants.AssetClass;
import com.abhi.saarthi.wealth.dto.dashboard.EmergencyFundStatus;
import com.abhi.saarthi.wealth.dto.dashboard.GoalProgress;
import com.abhi.saarthi.wealth.dto.dashboard.TargetAllocation;
import com.abhi.saarthi.wealth.entities.FinancialGoal;
import com.abhi.saarthi.wealth.entities.IncomeSource;
import com.abhi.saarthi.wealth.entities.InvestorProfile;
import com.abhi.saarthi.wealth.entities.Liability;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Everything known about one person's finances at one moment, computed once and shared by
 * the dashboard, the recommendation rules, the surplus planner and the projection.
 */
@Getter
@Builder
public class WealthContext {
    private final String username;
    private final LocalDate today;
    private final WealthProperties properties;
    /** Null when the user has not created a profile yet. */
    private final InvestorProfile profile;

    private final List<AssetView> assets;
    private final List<Liability> liabilities;
    private final List<IncomeSource> incomes;
    private final List<FinancialGoal> goals;

    private final Map<AssetClass, Double> classTotals;
    private final double totalAssets;
    private final double totalLiabilities;
    private final double totalInvested;

    private final double monthlyIncome;
    private final double monthlyExpenses;
    private final double monthlyEmi;
    private final double monthlyCommittedInvestments;

    private final TargetAllocation target;
    private final EmergencyFundStatus emergencyFund;
    private final List<GoalProgress> goalProgress;

    public double netWorth() {
        return totalAssets - totalLiabilities;
    }

    public double classTotal(AssetClass assetClass) {
        return classTotals.getOrDefault(assetClass, 0.0);
    }

    /** Equity + debt + gold: the part of the portfolio a target allocation applies to. */
    public double coreTotal() {
        return classTotal(AssetClass.EQUITY) + classTotal(AssetClass.DEBT) + classTotal(AssetClass.GOLD);
    }

    public double targetPercent(AssetClass assetClass) {
        return switch (assetClass) {
            case EQUITY -> target.getEquityPercent();
            case DEBT -> target.getDebtPercent();
            case GOLD -> target.getGoldPercent();
            default -> 0;
        };
    }

    /** Income left after living costs and EMIs (before committed SIPs). */
    public double monthlySavings() {
        return monthlyIncome - monthlyExpenses - monthlyEmi;
    }

    /** Savings not yet routed anywhere: the amount the surplus plan allocates. */
    public double investableSurplus() {
        return Math.max(0, monthlySavings() - monthlyCommittedInvestments);
    }

    public boolean hasProfile() {
        return profile != null;
    }

    public boolean expensesKnown() {
        return profile != null && profile.getMonthlyExpenses() != null;
    }
}
