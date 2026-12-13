package com.abhi.saarthi.wealth.service.engine.rules;

import com.abhi.saarthi.wealth.constants.*;
import com.abhi.saarthi.wealth.dto.dashboard.*;
import com.abhi.saarthi.wealth.service.engine.*;
import com.abhi.saarthi.wealth.util.Money;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/** Money parked in a savings account well beyond the emergency need is losing to inflation. */
@Component
@Order(50)
public class IdleCashRule implements RecommendationRule {
    @Override
    public List<Recommendation> evaluate(WealthContext ctx) {
        EmergencyFundStatus ef = ctx.getEmergencyFund();
        if (!"EXCESS".equals(ef.getStatus())) {
            return List.of();
        }
        double savingsCash = ctx.getAssets().stream()
                .filter(v -> v.asset().getAssetType() == AssetType.SAVINGS_ACCOUNT || v.asset().getAssetType() == AssetType.CASH)
                .mapToDouble(AssetView::value).sum();
        double excess = Math.min(savingsCash, Money.d(ef.getAvailable()) - Money.d(ef.getTargetAmount()));
        if (excess <= 0) {
            return List.of();
        }
        AssetClass mostUnderweight = Arrays.stream(new AssetClass[]{AssetClass.EQUITY, AssetClass.DEBT, AssetClass.GOLD})
                .min(Comparator.comparingDouble(c -> Money.pct(ctx.classTotal(c), ctx.coreTotal()) - ctx.targetPercent(c)))
                .orElse(AssetClass.EQUITY);
        return List.of(Recommendation.builder()
                .code("DEPLOY_IDLE_CASH")
                .severity(Severity.MEDIUM)
                .title("Put idle cash to work")
                .message(String.format("About %s in savings/cash sits above your %d-month emergency fund. Moving it toward %s (your most underweight class) keeps the emergency fund intact. If it is a large sum, stagger equity purchases over 3-6 months.",
                        Money.inr(excess), ef.getTargetMonths(), mostUnderweight.name().toLowerCase()))
                .suggestedAmount(Money.of(excess))
                .suggestedInstruments(Instruments.forClass(mostUnderweight))
                .build());
    }
}
