package com.abhi.saarthi.wealth.service.engine.rules;

import com.abhi.saarthi.wealth.constants.*;
import com.abhi.saarthi.wealth.dto.dashboard.*;
import com.abhi.saarthi.wealth.service.engine.*;
import com.abhi.saarthi.wealth.util.Money;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/** FDs, RDs and bonds maturing soon (or already matured and not updated). */
@Component
@Order(90)
public class MaturityRule implements RecommendationRule {
    @Override
    public List<Recommendation> evaluate(WealthContext ctx) {
        int window = ctx.getProperties().getMaturityAlertDays();
        List<Recommendation> out = new ArrayList<>();
        for (AssetView v : ctx.getAssets()) {
            if (v.asset().getMaturityDate() == null) {
                continue;
            }
            long days = java.time.temporal.ChronoUnit.DAYS.between(ctx.getToday(), v.asset().getMaturityDate());
            if (days < 0) {
                out.add(Recommendation.builder()
                        .code("MATURED_ASSET")
                        .severity(Severity.MEDIUM)
                        .title(v.asset().getName() + " has matured")
                        .message(String.format("It matured on %s. Mark it inactive or update its value, and decide where the %s goes so it does not sit idle.",
                                v.asset().getMaturityDate(), Money.inr(v.value())))
                        .relatedRefIds(List.of(v.refId()))
                        .build());
            } else if (days <= window) {
                out.add(Recommendation.builder()
                        .code("MATURING_SOON")
                        .severity(Severity.LOW)
                        .title(v.asset().getName() + " matures in " + days + " days")
                        .message(String.format("Plan the reinvestment now: check the emergency fund and goals first, then your most underweight asset class. Disable auto-renewal if the money has a better use."))
                        .relatedRefIds(List.of(v.refId()))
                        .build());
            }
        }
        return out;
    }
}
