package com.abhi.saarthi.wealth.service.engine;

import com.abhi.saarthi.wealth.dto.dashboard.Recommendation;
import com.abhi.saarthi.wealth.service.engine.rules.RecommendationRule;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

/**
 * Runs every rule (in @Order) and returns findings most-severe first.
 */
@Component
@RequiredArgsConstructor
public class RecommendationEngine {

    private final List<RecommendationRule> rules;

    public List<Recommendation> evaluate(WealthContext ctx) {
        return rules.stream()
                .flatMap(rule -> rule.evaluate(ctx).stream())
                .sorted(Comparator.comparing(Recommendation::getSeverity))
                .toList();
    }
}
