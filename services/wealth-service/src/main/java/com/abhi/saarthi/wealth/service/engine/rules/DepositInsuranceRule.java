package com.abhi.saarthi.wealth.service.engine.rules;

import com.abhi.saarthi.wealth.constants.*;
import com.abhi.saarthi.wealth.dto.dashboard.*;
import com.abhi.saarthi.wealth.service.engine.*;
import com.abhi.saarthi.wealth.util.Money;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/** DICGC insures bank deposits only up to a limit per depositor per bank. */
@Component
@Order(70)
public class DepositInsuranceRule implements RecommendationRule {
    @Override
    public List<Recommendation> evaluate(WealthContext ctx) {
        double limit = ctx.getProperties().getDepositInsuranceLimit();
        Map<String, List<AssetView>> byBank = ctx.getAssets().stream()
                .filter(v -> v.asset().getAssetType().isBankDeposit() && v.asset().getInstitution() != null)
                .collect(Collectors.groupingBy(v -> v.asset().getInstitution().trim().toUpperCase()));
        List<Recommendation> out = new ArrayList<>();
        byBank.forEach((bank, views) -> {
            double total = views.stream().mapToDouble(AssetView::value).sum();
            if (total > limit) {
                out.add(Recommendation.builder()
                        .code("DEPOSIT_INSURANCE_LIMIT")
                        .severity(Severity.MEDIUM)
                        .title("Deposits above insured limit at " + views.get(0).asset().getInstitution())
                        .message(String.format("You hold %s in savings and FDs at %s. DICGC insurance covers %s per depositor per bank; consider spreading the excess %s across another bank or holding FDs in a family member's name.",
                                Money.inr(total), views.get(0).asset().getInstitution(), Money.inr(limit), Money.inr(total - limit)))
                        .suggestedAmount(Money.of(total - limit))
                        .relatedRefIds(views.stream().map(AssetView::refId).toList())
                        .build());
            }
        });
        return out;
    }
}
