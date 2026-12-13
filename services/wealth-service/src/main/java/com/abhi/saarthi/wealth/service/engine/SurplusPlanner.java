package com.abhi.saarthi.wealth.service.engine;

import com.abhi.saarthi.wealth.constants.AssetClass;
import com.abhi.saarthi.wealth.constants.LiabilityType;
import com.abhi.saarthi.wealth.dto.dashboard.GoalProgress;
import com.abhi.saarthi.wealth.dto.dashboard.SurplusAllocation;
import com.abhi.saarthi.wealth.dto.dashboard.SurplusPlan;
import com.abhi.saarthi.wealth.util.Money;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * "Where should this month's surplus go?" - the standard planning waterfall:
 * <ol>
 *   <li>Prepay high-interest debt</li>
 *   <li>Build the emergency fund (spread over ~6 months)</li>
 *   <li>Fund goal shortfalls, essential goals first</li>
 *   <li>Split the rest across equity/debt/gold, filling the most underweight class first</li>
 * </ol>
 */
@Component
public class SurplusPlanner {

    private static final int EMERGENCY_BUILD_MONTHS = 6;

    public SurplusPlan plan(WealthContext ctx) {
        double surplus = ctx.investableSurplus();
        List<SurplusAllocation> items = new ArrayList<>();
        double remaining = surplus;

        double costlyDebt = ctx.getLiabilities().stream()
                .filter(l -> l.getInterestRate() != null && l.getInterestRate() >= ctx.getProperties().getHighInterestDebtRate()
                        || l.getLiabilityType() == LiabilityType.CREDIT_CARD || l.getLiabilityType() == LiabilityType.BNPL)
                .mapToDouble(l -> Money.d(l.getOutstandingAmount())).sum();
        remaining = take(items, remaining, costlyDebt, surplus, "Prepay high-interest debt",
                List.of("Loan prepayment"), "Guaranteed return equal to the loan rate");

        double gap = Money.d(ctx.getEmergencyFund().getGap());
        remaining = take(items, remaining, gap / EMERGENCY_BUILD_MONTHS, surplus, "Emergency fund",
                Instruments.EMERGENCY, String.format("Closes the %s gap in about %d months", Money.inr(gap), EMERGENCY_BUILD_MONTHS));

        for (GoalProgress goal : ctx.getGoalProgress()) {
            double need = Money.d(goal.getAdditionalMonthlyNeeded());
            remaining = take(items, remaining, need, surplus, "Goal: " + goal.getName(),
                    Arrays.asList(goal.getSuggestedInstruments().split(", ")),
                    String.format("Keeps the goal on track for %s", goal.getTargetDate()));
        }

        if (remaining > 0.5) {
            Map<AssetClass, Double> split = splitByDeficit(ctx, remaining);
            for (Map.Entry<AssetClass, Double> e : split.entrySet()) {
                if (e.getValue() < 0.5) continue;
                items.add(SurplusAllocation.builder()
                        .purpose("Long-term portfolio: " + e.getKey().name().toLowerCase())
                        .monthlyAmount(Money.of(e.getValue()))
                        .percent(Money.pct(e.getValue(), surplus))
                        .instruments(String.join(", ", Instruments.forClass(e.getKey())))
                        .reason(String.format("Moves the portfolio toward the %.0f%% %s target",
                                ctx.targetPercent(e.getKey()), e.getKey().name().toLowerCase()))
                        .build());
            }
        }
        return SurplusPlan.builder().monthlyInvestableSurplus(Money.of(surplus)).allocations(items).build();
    }

    /**
     * Splits {@code amount} so the portfolio after investing is as close to target as possible:
     * money goes to classes below target in proportion to their shortfall; once none are short,
     * it follows the target weights.
     */
    Map<AssetClass, Double> splitByDeficit(WealthContext ctx, double amount) {
        List<AssetClass> core = List.of(AssetClass.EQUITY, AssetClass.DEBT, AssetClass.GOLD);
        double after = ctx.coreTotal() + amount;
        Map<AssetClass, Double> deficits = new EnumMap<>(AssetClass.class);
        double totalDeficit = 0;
        for (AssetClass c : core) {
            double d = Math.max(0, after * ctx.targetPercent(c) / 100 - ctx.classTotal(c));
            deficits.put(c, d);
            totalDeficit += d;
        }
        Map<AssetClass, Double> split = new EnumMap<>(AssetClass.class);
        if (totalDeficit <= 0) {
            core.forEach(c -> split.put(c, amount * ctx.targetPercent(c) / 100));
            return split;
        }
        double scale = Math.min(1, amount / totalDeficit);
        double used = 0;
        for (AssetClass c : core) {
            double v = deficits.get(c) * scale;
            split.put(c, v);
            used += v;
        }
        double leftover = amount - used;
        if (leftover > 0) {
            for (AssetClass c : core) {
                split.merge(c, leftover * ctx.targetPercent(c) / 100, Double::sum);
            }
        }
        return split;
    }

    private double take(List<SurplusAllocation> items, double remaining, double need, double surplus,
                        String purpose, List<String> instruments, String reason) {
        if (remaining <= 0 || need <= 0) {
            return remaining;
        }
        double amount = Math.min(remaining, need);
        items.add(SurplusAllocation.builder()
                .purpose(purpose)
                .monthlyAmount(Money.of(amount))
                .percent(Money.pct(amount, surplus))
                .instruments(String.join(", ", instruments))
                .reason(reason)
                .build());
        return remaining - amount;
    }
}
