package com.abhi.saarthi.wealth.service.engine.rules;

import com.abhi.saarthi.wealth.constants.*;
import com.abhi.saarthi.wealth.dto.dashboard.*;
import com.abhi.saarthi.wealth.service.engine.*;
import com.abhi.saarthi.wealth.util.Money;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/** Spending more than you earn, or EMIs eating too much of income. */
@Component
@Order(40)
public class CashflowHealthRule implements RecommendationRule {
    @Override
    public List<Recommendation> evaluate(WealthContext ctx) {
        List<Recommendation> out = new ArrayList<>();
        double income = ctx.getMonthlyIncome();
        if (income <= 0) {
            out.add(Recommendation.builder()
                    .code("ADD_INCOME_SOURCES")
                    .severity(Severity.INFO)
                    .title("Add your income sources")
                    .message("No current income is recorded, so savings rate, surplus plan and projections cannot be calculated.")
                    .build());
            return out;
        }
        double emiShare = ctx.getMonthlyEmi() * 100 / income;
        if (emiShare > ctx.getProperties().getMaxEmiToIncomePercent()) {
            out.add(Recommendation.builder()
                    .code("HIGH_EMI_BURDEN")
                    .severity(Severity.HIGH)
                    .title("EMIs take too large a share of income")
                    .message(String.format("EMIs of %s are %.0f%% of monthly income (comfortable limit: %.0f%%). Avoid new loans and consider prepaying the costliest one.",
                            Money.inr(ctx.getMonthlyEmi()), emiShare, ctx.getProperties().getMaxEmiToIncomePercent()))
                    .build());
        }
        if (ctx.expensesKnown() && ctx.monthlySavings() < 0) {
            out.add(Recommendation.builder()
                    .code("NEGATIVE_CASHFLOW")
                    .severity(Severity.HIGH)
                    .title("You are spending more than you earn")
                    .message(String.format("Expenses plus EMIs exceed income by %s a month. Fix this before any new investment.",
                            Money.inr(-ctx.monthlySavings())))
                    .suggestedAmount(Money.of(-ctx.monthlySavings()))
                    .build());
        }
        return out;
    }
}
