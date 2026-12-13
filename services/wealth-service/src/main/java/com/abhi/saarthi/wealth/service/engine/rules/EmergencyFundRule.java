package com.abhi.saarthi.wealth.service.engine.rules;

import com.abhi.saarthi.wealth.constants.*;
import com.abhi.saarthi.wealth.dto.dashboard.*;
import com.abhi.saarthi.wealth.service.engine.*;
import com.abhi.saarthi.wealth.util.Money;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/** An emergency fund keeps a job loss or hospital bill from forcing you to sell investments at a bad time. */
@Component
@Order(30)
public class EmergencyFundRule implements RecommendationRule {
    @Override
    public List<Recommendation> evaluate(WealthContext ctx) {
        EmergencyFundStatus ef = ctx.getEmergencyFund();
        if (!"UNDERFUNDED".equals(ef.getStatus())) {
            return List.of();
        }
        return List.of(Recommendation.builder()
                .code("BUILD_EMERGENCY_FUND")
                .severity(Severity.HIGH)
                .title("Top up your emergency fund")
                .message(String.format("You have %s in liquid savings, about %.1f months of expenses and EMIs. The target is %d months (%s), so the gap is %s. Fill this before adding to long-term investments.",
                        Money.inr(Money.d(ef.getAvailable())), ef.getMonthsCovered(), ef.getTargetMonths(),
                        Money.inr(Money.d(ef.getTargetAmount())), Money.inr(Money.d(ef.getGap()))))
                .suggestedAmount(ef.getGap())
                .suggestedInstruments(Instruments.EMERGENCY)
                .build());
    }
}
