package com.abhi.saarthi.wealth.service.engine;

import com.abhi.saarthi.wealth.config.WealthProperties;
import com.abhi.saarthi.wealth.constants.AssetClass;
import com.abhi.saarthi.wealth.constants.Status;
import com.abhi.saarthi.wealth.dto.dashboard.EmergencyFundStatus;
import com.abhi.saarthi.wealth.dto.dashboard.GoalProgress;
import com.abhi.saarthi.wealth.dto.dashboard.TargetAllocation;
import com.abhi.saarthi.wealth.entities.*;
import com.abhi.saarthi.wealth.repository.*;
import com.abhi.saarthi.wealth.util.Money;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;

/**
 * Loads a user's records and resolves every derived number once.
 */
@Component
@RequiredArgsConstructor
public class WealthContextBuilder {

    private final AssetRepository assetRepository;
    private final LiabilityRepository liabilityRepository;
    private final IncomeSourceRepository incomeSourceRepository;
    private final FinancialGoalRepository goalRepository;
    private final InvestorProfileRepository profileRepository;
    private final ValuationEngine valuationEngine;
    private final AllocationEngine allocationEngine;
    private final GoalEngine goalEngine;
    private final WealthProperties properties;

    @Transactional(readOnly = true)
    public WealthContext build(String username, LocalDate today) {
        int active = Status.ApplicationStatus.ACTIVE;
        InvestorProfile profile = profileRepository.findByUsername(username).orElse(null);
        List<Asset> assets = assetRepository.findByUsernameAndStatus(username, active);
        List<Liability> liabilities = liabilityRepository.findByUsernameAndStatus(username, active).stream()
                .filter(l -> Money.d(l.getOutstandingAmount()) > 0).toList();
        List<IncomeSource> incomes = incomeSourceRepository.findByUsernameAndStatus(username, active).stream()
                .filter(i -> isCurrent(i, today)).toList();
        List<FinancialGoal> goals = goalRepository.findByUsernameAndStatus(username, active);
        return build(username, today, profile, assets, liabilities, incomes, goals);
    }

    /** Pure overload: no repository access, used directly by unit tests. */
    public WealthContext build(String username, LocalDate today, InvestorProfile profile, List<Asset> assets,
                               List<Liability> liabilities, List<IncomeSource> incomes, List<FinancialGoal> goals) {
        List<AssetView> views = assets.stream().map(a -> new AssetView(a,
                valuationEngine.effectiveValue(a, today),
                valuationEngine.exposure(a),
                valuationEngine.liquidity(a, today),
                valuationEngine.isEmergencyEligible(a))).toList();

        Map<AssetClass, Double> classTotals = new EnumMap<>(AssetClass.class);
        for (AssetView view : views) {
            view.exposure().forEach((cls, share) -> classTotals.merge(cls, view.value() * share, Double::sum));
        }
        double totalAssets = views.stream().mapToDouble(AssetView::value).sum();
        double totalInvested = views.stream().mapToDouble(v -> v.asset().getInvestedAmount() != null
                ? v.asset().getInvestedAmount().doubleValue() : v.value()).sum();
        double totalLiabilities = liabilities.stream().mapToDouble(l -> Money.d(l.getOutstandingAmount())).sum();

        double monthlyIncome = incomes.stream().mapToDouble(WealthContextBuilder::monthlyEquivalent).sum();
        double monthlyEmi = liabilities.stream().mapToDouble(l -> Money.d(l.getEmi())).sum();
        double monthlyExpenses = profile != null ? Money.d(profile.getMonthlyExpenses()) : 0;
        double committed = views.stream()
                .filter(v -> v.asset().getMaturityDate() == null || v.asset().getMaturityDate().isAfter(today))
                .mapToDouble(v -> Money.d(v.asset().getMonthlyContribution())).sum();

        TargetAllocation target = allocationEngine.target(profile, today);
        EmergencyFundStatus emergency = emergencyFund(profile, views, monthlyExpenses, monthlyEmi);
        List<GoalProgress> goalProgress = goals.stream()
                .sorted(Comparator.comparing(FinancialGoal::getPriority, Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(FinancialGoal::getTargetDate))
                .map(g -> goalEngine.progress(g, views.stream()
                        .filter(v -> Objects.equals(v.asset().getGoalRefId(), g.getRefId())).toList(), today))
                .toList();

        return WealthContext.builder()
                .username(username).today(today).properties(properties).profile(profile)
                .assets(views).liabilities(liabilities).incomes(incomes).goals(goals)
                .classTotals(classTotals)
                .totalAssets(totalAssets).totalLiabilities(totalLiabilities).totalInvested(totalInvested)
                .monthlyIncome(monthlyIncome).monthlyExpenses(monthlyExpenses).monthlyEmi(monthlyEmi)
                .monthlyCommittedInvestments(committed)
                .target(target).emergencyFund(emergency).goalProgress(goalProgress)
                .build();
    }

    public static double monthlyEquivalent(IncomeSource income) {
        return Money.d(income.getAmount()) * income.getFrequency().getTimesPerYear() / 12.0;
    }

    private static boolean isCurrent(IncomeSource income, LocalDate today) {
        return (income.getStartDate() == null || !income.getStartDate().isAfter(today))
                && (income.getEndDate() == null || !income.getEndDate().isBefore(today));
    }

    private EmergencyFundStatus emergencyFund(InvestorProfile profile, List<AssetView> views, double expenses, double emi) {
        double available = views.stream().filter(AssetView::emergencyEligible).mapToDouble(AssetView::value).sum();
        int months = profile != null && profile.getEmergencyFundMonths() != null
                ? profile.getEmergencyFundMonths() : properties.getDefaultEmergencyFundMonths();
        if (profile == null || profile.getMonthlyExpenses() == null) {
            return EmergencyFundStatus.builder().targetMonths(months).available(Money.of(available))
                    .status("NOT_CONFIGURED").build();
        }
        double need = expenses + emi;
        double target = need * months;
        double covered = need == 0 ? 0 : available / need;
        String status = available < target ? "UNDERFUNDED"
                : available > target * properties.getIdleCashMultiplier() ? "EXCESS" : "ADEQUATE";
        return EmergencyFundStatus.builder()
                .monthlyNeed(Money.of(need))
                .targetMonths(months)
                .targetAmount(Money.of(target))
                .available(Money.of(available))
                .monthsCovered(Money.round2(covered))
                .gap(Money.of(Math.max(0, target - available)))
                .status(status)
                .build();
    }
}
