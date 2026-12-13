package com.abhi.saarthi.wealth.service.engine;

import com.abhi.saarthi.wealth.config.WealthProperties;
import com.abhi.saarthi.wealth.constants.AssetClass;
import com.abhi.saarthi.wealth.dto.dashboard.GoalProgress;
import com.abhi.saarthi.wealth.entities.FinancialGoal;
import com.abhi.saarthi.wealth.util.Money;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

/**
 * Goal maths: inflate the target to its date, project the earmarked corpus forward, and
 * work out the monthly SIP that closes the gap.
 */
@Component
@RequiredArgsConstructor
public class GoalEngine {

    private final WealthProperties properties;

    public GoalProgress progress(FinancialGoal goal, List<AssetView> linkedAssets, LocalDate today) {
        double years = FinanceMath.years(today, goal.getTargetDate());
        long months = FinanceMath.months(today, goal.getTargetDate());
        double inflation = goal.getInflationPercent() != null ? goal.getInflationPercent() : properties.getDefaultInflationPercent();
        double expectedReturn = goal.getExpectedReturnPercent() != null ? goal.getExpectedReturnPercent() : assumedReturn(years);

        double inflatedTarget = FinanceMath.compound(Money.d(goal.getTargetAmount()), inflation, 1, years);
        double corpus = linkedAssets.stream().mapToDouble(AssetView::value).sum();
        double contribution = linkedAssets.stream().mapToDouble(a -> Money.d(a.asset().getMonthlyContribution())).sum();
        double projected = FinanceMath.futureValue(corpus, expectedReturn, months)
                + FinanceMath.futureValueOfSip(contribution, expectedReturn, months);
        double required = FinanceMath.requiredMonthlyInvestment(inflatedTarget, corpus, expectedReturn, months);
        boolean onTrack = projected >= inflatedTarget;

        return GoalProgress.builder()
                .refId(String.valueOf(goal.getRefId()))
                .name(goal.getName())
                .priority(goal.getPriority())
                .targetDate(goal.getTargetDate())
                .yearsLeft(Money.round2(years))
                .targetInTodaysMoney(goal.getTargetAmount())
                .inflatedTarget(Money.of(inflatedTarget))
                .currentCorpus(Money.of(corpus))
                .currentMonthlyContribution(Money.of(contribution))
                .projectedCorpus(Money.of(projected))
                .progressPercent(Math.min(100, Money.pct(corpus, inflatedTarget)))
                .assumedReturnPercent(Money.round2(expectedReturn))
                .requiredMonthlyInvestment(Money.of(required))
                .additionalMonthlyNeeded(Money.of(onTrack ? 0 : Math.max(0, required - contribution)))
                .onTrack(onTrack)
                .suggestedInstruments(String.join(", ", Instruments.forHorizon(years)))
                .build();
    }

    /**
     * Return assumed for a goal when none is given: debt-like for short goals,
     * a 50/50 blend for 3-7 years, mostly equity (80/20) beyond that.
     */
    public double assumedReturn(double years) {
        double equity = properties.expectedReturnOf(AssetClass.EQUITY);
        double debt = properties.expectedReturnOf(AssetClass.DEBT);
        if (years < 3) return debt;
        if (years < 7) return 0.5 * equity + 0.5 * debt;
        return 0.8 * equity + 0.2 * debt;
    }
}
