package com.abhi.saarthi.wealth.service.engine.rules;

import com.abhi.saarthi.wealth.constants.*;
import com.abhi.saarthi.wealth.dto.dashboard.*;
import com.abhi.saarthi.wealth.service.engine.*;
import com.abhi.saarthi.wealth.util.Money;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/** Portfolio has drifted outside the band around its target mix. */
@Component
@Order(60)
public class AllocationDriftRule implements RecommendationRule {
    private final AllocationEngine allocationEngine;

    public AllocationDriftRule(AllocationEngine allocationEngine) {
        this.allocationEngine = allocationEngine;
    }

    @Override
    public List<Recommendation> evaluate(WealthContext ctx) {
        List<Recommendation> out = new ArrayList<>();
        for (RebalanceAction action : allocationEngine.rebalance(ctx)) {
            if ("HOLD".equals(action.getAction())) {
                continue;
            }
            String cls = action.getAssetClass().name().toLowerCase();
            double actual = Money.pct(Money.d(action.getCurrentAmount()), ctx.coreTotal());
            double target = ctx.targetPercent(action.getAssetClass());
            boolean add = "ADD".equals(action.getAction());
            double locked = ctx.getAssets().stream()
                    .filter(v -> v.liquidity() == LiquidityBucket.LOCKED_IN || v.liquidity() == LiquidityBucket.ILLIQUID)
                    .mapToDouble(v -> v.amountIn(action.getAssetClass())).sum();
            String advice;
            if (add) {
                advice = "Direct new investments here first.";
            } else if (locked > 0) {
                advice = String.format("%s of it is locked in (EPF/PPF/NPS/ELSS and similar) and cannot be sold, so rebalance by sending new money to the underweight classes instead of selling.",
                        Money.inr(locked));
            } else {
                advice = "Pause fresh money into it; if trimming, prefer tax-efficient switches (LTCG exemption, tax-loss harvesting).";
            }
            out.add(Recommendation.builder()
                    .code(add ? "UNDERWEIGHT_" + action.getAssetClass() : "OVERWEIGHT_" + action.getAssetClass())
                    .severity(Severity.MEDIUM)
                    .title(String.format("%s is %s target", capitalise(cls), add ? "below" : "above"))
                    .message(String.format("%s is %.1f%% of your portfolio against a %.1f%% target (%s %s). %s",
                            capitalise(cls), actual, target, add ? "short by" : "over by", Money.inr(Math.abs(Money.d(action.getDelta()))),
                            advice))
                    .suggestedAmount(Money.of(Math.abs(Money.d(action.getDelta()))))
                    .suggestedInstruments(add ? Instruments.forClass(action.getAssetClass()) : List.of())
                    .build());
        }
        return out;
    }

    private static String capitalise(String s) {
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }
}
