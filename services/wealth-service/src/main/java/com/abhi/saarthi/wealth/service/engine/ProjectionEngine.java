package com.abhi.saarthi.wealth.service.engine;

import com.abhi.saarthi.wealth.constants.AssetClass;
import com.abhi.saarthi.wealth.dto.dashboard.ProjectionPoint;
import com.abhi.saarthi.wealth.entities.Liability;
import com.abhi.saarthi.wealth.util.Money;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * Month-by-month net-worth projection.
 * <ul>
 *   <li>Each asset class compounds at its expected return (wealth.advisor.expected-return).</li>
 *   <li>Existing SIP/RD/EPF contributions continue into the classes they already go to.</li>
 *   <li>The investable surplus is invested per the target allocation.</li>
 *   <li>Loans amortise with their EMI; once a loan closes, its EMI is invested too.</li>
 *   <li>Income is held flat (no hikes), which keeps the projection conservative.</li>
 * </ul>
 */
@Component
@RequiredArgsConstructor
public class ProjectionEngine {

    public static final int MAX_YEARS = 40;

    public List<ProjectionPoint> project(WealthContext ctx, int years) {
        int horizon = Math.max(1, Math.min(MAX_YEARS, years));
        var props = ctx.getProperties();

        Map<AssetClass, Double> balances = new EnumMap<>(AssetClass.class);
        Map<AssetClass, Double> monthlyRate = new EnumMap<>(AssetClass.class);
        for (AssetClass c : AssetClass.values()) {
            balances.put(c, ctx.classTotal(c));
            monthlyRate.put(c, FinanceMath.monthlyRate(props.expectedReturnOf(c)));
        }

        Map<AssetClass, Double> committedByClass = new EnumMap<>(AssetClass.class);
        for (AssetView v : ctx.getAssets()) {
            double sip = Money.d(v.asset().getMonthlyContribution());
            if (sip > 0 && (v.asset().getMaturityDate() == null || v.asset().getMaturityDate().isAfter(ctx.getToday()))) {
                v.exposure().forEach((c, share) -> committedByClass.merge(c, sip * share, Double::sum));
            }
        }
        double surplus = ctx.investableSurplus();

        List<double[]> loans = new ArrayList<>(); // [outstanding, monthlyRate, emi]
        for (Liability l : ctx.getLiabilities()) {
            double r = l.getInterestRate() == null ? 0 : l.getInterestRate() / 1200.0;
            loans.add(new double[]{Money.d(l.getOutstandingAmount()), r, Money.d(l.getEmi())});
        }

        List<ProjectionPoint> points = new ArrayList<>();
        points.add(point(0, ctx, balances, loans, 0));
        double contributions = 0;
        for (int month = 1; month <= horizon * 12; month++) {
            double freedEmi = 0;
            for (double[] loan : loans) {
                if (loan[0] <= 0) {
                    freedEmi += loan[2];
                    continue;
                }
                loan[0] = loan[2] > 0 ? Math.max(0, loan[0] * (1 + loan[1]) - loan[2]) : loan[0];
            }
            double fresh = surplus + freedEmi;
            for (AssetClass c : AssetClass.values()) {
                double add = committedByClass.getOrDefault(c, 0.0) + fresh * ctx.targetPercent(c) / 100;
                balances.put(c, (balances.get(c) + add) * (1 + monthlyRate.get(c)));
                contributions += add;
            }
            if (month % 12 == 0) {
                points.add(point(month / 12, ctx, balances, loans, contributions));
            }
        }
        return points;
    }

    private ProjectionPoint point(int year, WealthContext ctx, Map<AssetClass, Double> balances, List<double[]> loans, double contributions) {
        double assets = balances.values().stream().mapToDouble(Double::doubleValue).sum();
        double debt = loans.stream().mapToDouble(l -> l[0]).sum();
        return ProjectionPoint.builder()
                .year(year)
                .date(ctx.getToday().plusYears(year))
                .projectedAssets(Money.of(assets))
                .projectedLiabilities(Money.of(debt))
                .projectedNetWorth(Money.of(assets - debt))
                .cumulativeContributions(Money.of(contributions))
                .build();
    }
}
