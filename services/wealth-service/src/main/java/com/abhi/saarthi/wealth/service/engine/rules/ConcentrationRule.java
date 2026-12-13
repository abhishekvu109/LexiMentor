package com.abhi.saarthi.wealth.service.engine.rules;

import com.abhi.saarthi.wealth.constants.*;
import com.abhi.saarthi.wealth.dto.dashboard.*;
import com.abhi.saarthi.wealth.service.engine.*;
import com.abhi.saarthi.wealth.util.Money;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/** Single stocks and speculative assets should not dominate the portfolio. */
@Component
@Order(80)
public class ConcentrationRule implements RecommendationRule {
    @Override
    public List<Recommendation> evaluate(WealthContext ctx) {
        double financial = ctx.getTotalAssets() - ctx.classTotal(AssetClass.REAL_ESTATE);
        if (financial <= 0) {
            return List.of();
        }
        List<Recommendation> out = new ArrayList<>();
        double stockCap = ctx.getProperties().getSingleStockConcentrationPercent();
        for (AssetView v : ctx.getAssets()) {
            if (v.asset().getAssetType() == AssetType.STOCK && v.value() * 100 / financial > stockCap) {
                out.add(Recommendation.builder()
                        .code("SINGLE_STOCK_CONCENTRATION")
                        .severity(Severity.MEDIUM)
                        .title("Concentrated position in " + v.asset().getName())
                        .message(String.format("%s is %.1f%% of your financial assets (guideline: under %.0f%%). One company's bad year should not set back your plan; consider diversifying gains into index funds.",
                                v.asset().getName(), v.value() * 100 / financial, stockCap))
                        .relatedRefIds(List.of(v.refId()))
                        .build());
            }
        }
        double alt = ctx.classTotal(AssetClass.ALTERNATIVE);
        double altCap = ctx.getProperties().getAlternativeCapPercent();
        if (alt * 100 / financial > altCap) {
            out.add(Recommendation.builder()
                    .code("ALTERNATIVE_OVER_CAP")
                    .severity(Severity.MEDIUM)
                    .title("High exposure to speculative assets")
                    .message(String.format("Crypto/other alternatives are %.1f%% of financial assets. Keeping them under %.0f%% limits the damage of a crash.",
                            alt * 100 / financial, altCap))
                    .suggestedAmount(Money.of(alt - financial * altCap / 100))
                    .build());
        }
        return out;
    }
}
