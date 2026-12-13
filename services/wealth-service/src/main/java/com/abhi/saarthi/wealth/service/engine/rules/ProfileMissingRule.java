package com.abhi.saarthi.wealth.service.engine.rules;

import com.abhi.saarthi.wealth.constants.*;
import com.abhi.saarthi.wealth.dto.dashboard.*;
import com.abhi.saarthi.wealth.service.engine.*;
import com.abhi.saarthi.wealth.util.Money;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/** Without age, risk appetite and expenses, every other rule runs on defaults. */
@Component
@Order(10)
public class ProfileMissingRule implements RecommendationRule {
    @Override
    public List<Recommendation> evaluate(WealthContext ctx) {
        if (ctx.hasProfile() && ctx.expensesKnown()) {
            return List.of();
        }
        return List.of(Recommendation.builder()
                .code("COMPLETE_PROFILE")
                .severity(Severity.INFO)
                .title("Complete your investor profile")
                .message("Add your birth year, risk appetite and monthly expenses. Until then the target allocation uses a default age and the emergency-fund and surplus checks are skipped.")
                .build());
    }
}
