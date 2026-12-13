package com.abhi.saarthi.wealth.service.engine;

import com.abhi.saarthi.wealth.config.WealthProperties;
import com.abhi.saarthi.wealth.constants.AssetClass;
import com.abhi.saarthi.wealth.constants.RiskAppetite;
import com.abhi.saarthi.wealth.dto.dashboard.AllocationSlice;
import com.abhi.saarthi.wealth.dto.dashboard.RebalanceAction;
import com.abhi.saarthi.wealth.dto.dashboard.TargetAllocation;
import com.abhi.saarthi.wealth.entities.InvestorProfile;
import com.abhi.saarthi.wealth.util.Money;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Target allocation and drift.
 * <p>
 * Default target follows the age-based rule of thumb: equity = 100 - age, shifted by risk appetite
 * and clamped; a fixed slice of gold as a hedge; the rest in debt. The emergency fund (cash) and
 * real estate are kept outside the target because they serve different jobs.
 */
@Component
@RequiredArgsConstructor
public class AllocationEngine {

    private final WealthProperties properties;

    public TargetAllocation target(InvestorProfile profile, LocalDate today) {
        if (profile != null && profile.getTargetEquityPercent() != null && profile.getTargetDebtPercent() != null) {
            double gold = profile.getTargetGoldPercent() != null ? profile.getTargetGoldPercent()
                    : Math.max(0, 100 - profile.getTargetEquityPercent() - profile.getTargetDebtPercent());
            return normalise(profile.getTargetEquityPercent(), profile.getTargetDebtPercent(), gold, "Custom target from profile");
        }
        int age = profile != null && profile.getBirthYear() != null
                ? today.getYear() - profile.getBirthYear() : properties.getDefaultAge();
        RiskAppetite appetite = profile != null && profile.getRiskAppetite() != null ? profile.getRiskAppetite() : RiskAppetite.MODERATE;
        double equity = properties.getEquityBase() - age + properties.riskAdjustmentOf(appetite);
        equity = Math.max(properties.getEquityMinPercent(), Math.min(properties.getEquityMaxPercent(), equity));
        double gold = properties.getGoldTargetPercent();
        double debt = Math.max(0, 100 - equity - gold);
        String basis = String.format("Age %d%s, %s risk: equity = %d - age %+d, clamped to %d-%d%%; gold %d%%; rest debt",
                age, profile != null && profile.getBirthYear() != null ? "" : " (default)", appetite.name().toLowerCase(),
                properties.getEquityBase(), properties.riskAdjustmentOf(appetite),
                properties.getEquityMinPercent(), properties.getEquityMaxPercent(), properties.getGoldTargetPercent());
        return normalise(equity, debt, gold, basis);
    }

    public List<AllocationSlice> slices(WealthContext ctx) {
        double total = ctx.getTotalAssets();
        double core = ctx.coreTotal();
        List<AllocationSlice> slices = new ArrayList<>();
        for (AssetClass assetClass : AssetClass.values()) {
            double amount = ctx.classTotal(assetClass);
            if (amount <= 0 && !assetClass.isCoreFinancial()) {
                continue;
            }
            AllocationSlice.AllocationSliceBuilder slice = AllocationSlice.builder()
                    .assetClass(assetClass)
                    .amount(Money.of(amount))
                    .percentOfTotal(Money.pct(amount, total));
            if (assetClass.isCoreFinancial()) {
                double actual = Money.pct(amount, core);
                double target = ctx.targetPercent(assetClass);
                slice.percentOfPortfolio(actual).targetPercent(target).driftPercent(Money.round2(actual - target));
            }
            slices.add(slice.build());
        }
        return slices;
    }

    public List<RebalanceAction> rebalance(WealthContext ctx) {
        double core = ctx.coreTotal();
        List<RebalanceAction> actions = new ArrayList<>();
        if (core <= 0) {
            return actions;
        }
        for (AssetClass assetClass : List.of(AssetClass.EQUITY, AssetClass.DEBT, AssetClass.GOLD)) {
            double current = ctx.classTotal(assetClass);
            double target = core * ctx.targetPercent(assetClass) / 100.0;
            double drift = Money.pct(current, core) - ctx.targetPercent(assetClass);
            String action = Math.abs(drift) <= properties.getRebalanceBandPercent() ? "HOLD" : (drift < 0 ? "ADD" : "TRIM");
            actions.add(RebalanceAction.builder()
                    .assetClass(assetClass)
                    .currentAmount(Money.of(current))
                    .targetAmount(Money.of(target))
                    .delta(Money.of(target - current))
                    .action(action)
                    .build());
        }
        return actions;
    }

    private TargetAllocation normalise(double equity, double debt, double gold, String basis) {
        double sum = equity + debt + gold;
        if (sum <= 0) {
            return TargetAllocation.builder().equityPercent(0d).debtPercent(100d).goldPercent(0d).basis(basis).build();
        }
        return TargetAllocation.builder()
                .equityPercent(Money.round2(equity * 100 / sum))
                .debtPercent(Money.round2(debt * 100 / sum))
                .goldPercent(Money.round2(gold * 100 / sum))
                .basis(basis)
                .build();
    }
}
