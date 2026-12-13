package com.abhi.saarthi.wealth.service.engine.rules;

import com.abhi.saarthi.wealth.constants.*;
import com.abhi.saarthi.wealth.dto.dashboard.*;
import com.abhi.saarthi.wealth.service.engine.*;
import com.abhi.saarthi.wealth.util.Money;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/** Goals that current contributions will not reach in time. */
@Component
@Order(100)
public class GoalShortfallRule implements RecommendationRule {
    @Override
    public List<Recommendation> evaluate(WealthContext ctx) {
        List<Recommendation> out = new ArrayList<>();
        for (GoalProgress g : ctx.getGoalProgress()) {
            if (Boolean.TRUE.equals(g.getOnTrack())) {
                continue;
            }
            boolean noTime = g.getYearsLeft() != null && g.getYearsLeft() <= 0;
            out.add(Recommendation.builder()
                    .code(noTime ? "GOAL_DUE" : "GOAL_SHORTFALL")
                    .severity(g.getPriority() == GoalPriority.ESSENTIAL ? Severity.HIGH : Severity.MEDIUM)
                    .title(noTime ? "Goal date reached: " + g.getName() : "Goal off track: " + g.getName())
                    .message(noTime
                            ? String.format("The target date has passed with %s of %s saved. Move the date or close the goal.",
                                Money.inr(Money.d(g.getCurrentCorpus())), Money.inr(Money.d(g.getInflatedTarget())))
                            : String.format("Needs %s by %s (inflation-adjusted). At the current pace it reaches %s. Invest about %s more per month, and earmark the assets you add to this goal.",
                                Money.inr(Money.d(g.getInflatedTarget())), g.getTargetDate(), Money.inr(Money.d(g.getProjectedCorpus())),
                                Money.inr(Money.d(g.getAdditionalMonthlyNeeded()))))
                    .suggestedAmount(g.getAdditionalMonthlyNeeded())
                    .suggestedInstruments(Arrays.asList(g.getSuggestedInstruments().split(", ")))
                    .relatedRefIds(List.of(g.getRefId()))
                    .build());
        }
        return out;
    }
}
