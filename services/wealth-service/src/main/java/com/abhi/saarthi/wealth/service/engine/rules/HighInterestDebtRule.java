package com.abhi.saarthi.wealth.service.engine.rules;

import com.abhi.saarthi.wealth.constants.*;
import com.abhi.saarthi.wealth.dto.dashboard.*;
import com.abhi.saarthi.wealth.service.engine.*;
import com.abhi.saarthi.wealth.util.Money;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/** Prepaying a 14% loan is a guaranteed 14% return, which no investment reliably beats. */
@Component
@Order(20)
public class HighInterestDebtRule implements RecommendationRule {
    @Override
    public List<Recommendation> evaluate(WealthContext ctx) {
        double threshold = ctx.getProperties().getHighInterestDebtRate();
        var costly = ctx.getLiabilities().stream()
                .filter(l -> l.getInterestRate() != null && l.getInterestRate() >= threshold
                        || l.getLiabilityType() == LiabilityType.CREDIT_CARD || l.getLiabilityType() == LiabilityType.BNPL)
                .toList();
        if (costly.isEmpty()) {
            return List.of();
        }
        double outstanding = costly.stream().mapToDouble(l -> Money.d(l.getOutstandingAmount())).sum();
        String names = costly.stream().map(l -> l.getName() + (l.getInterestRate() != null ? " @ " + l.getInterestRate() + "%" : ""))
                .collect(Collectors.joining(", "));
        return List.of(Recommendation.builder()
                .code("PAY_HIGH_INTEREST_DEBT")
                .severity(Severity.CRITICAL)
                .title("Clear high-interest debt before investing")
                .message(String.format("%s outstanding on %s. Repaying this is a guaranteed return above what equity is expected to deliver, so route surplus here first (highest rate first).",
                        Money.inr(outstanding), names))
                .suggestedAmount(Money.of(outstanding))
                .suggestedInstruments(List.of("Loan prepayment", "Pay credit-card balance in full"))
                .relatedRefIds(costly.stream().map(l -> String.valueOf(l.getRefId())).toList())
                .build());
    }
}
