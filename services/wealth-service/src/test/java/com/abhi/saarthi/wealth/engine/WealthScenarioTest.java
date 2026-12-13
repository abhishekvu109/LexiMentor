package com.abhi.saarthi.wealth.engine;

import com.abhi.saarthi.wealth.constants.*;
import com.abhi.saarthi.wealth.dto.dashboard.*;
import com.abhi.saarthi.wealth.entities.*;
import com.abhi.saarthi.wealth.service.engine.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.abhi.saarthi.wealth.engine.TestData.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * A realistic household run through context -> rules -> surplus plan -> projection.
 */
class WealthScenarioTest {

    private WealthContext ctx;
    private Asset savings;
    private Asset fd;

    @BeforeEach
    void setUp() {
        savings = asset("HDFC Savings", AssetType.SAVINGS_ACCOUNT, 100_000);
        savings.setInstitution("HDFC Bank");
        fd = asset("HDFC FD", AssetType.FIXED_DEPOSIT, 600_000);
        fd.setInstitution("hdfc bank ");
        fd.setMaturityDate(TODAY.plusDays(20));
        Asset equity = fund("Nifty 50 Index", MutualFundCategory.INDEX_FUND, 800_000, 1_000_000);
        Liability card = loan("Credit card", LiabilityType.CREDIT_CARD, 50_000, 36.0, null);
        IncomeSource salary = income("Salary", 200_000, Frequency.MONTHLY);
        FinancialGoal house = goal("House down payment", 5_000_000, TODAY.plusYears(5), GoalPriority.ESSENTIAL);

        ctx = CONTEXT.build(USER, TODAY, profile(33, RiskAppetite.MODERATE, 50_000.0),
                List.of(savings, fd, equity), List.of(card), List.of(salary), List.of(house));
    }

    @Test
    void totals() {
        assertEquals(1_700_000, ctx.getTotalAssets(), 0.01);
        assertEquals(1_650_000, ctx.netWorth(), 0.01);
        assertEquals(200_000, ctx.getMonthlyIncome(), 0.01);
        assertEquals(150_000, ctx.investableSurplus(), 0.01);
        assertEquals("EXCESS", ctx.getEmergencyFund().getStatus()); // 7L liquid vs 3L target
    }

    @Test
    void recommendationsAreRankedAndCoverTheRightIssues() {
        List<Recommendation> recs = RECOMMENDATIONS.evaluate(ctx);
        assertEquals("PAY_HIGH_INTEREST_DEBT", recs.get(0).getCode());
        assertEquals(Severity.CRITICAL, recs.get(0).getSeverity());

        List<String> codes = recs.stream().map(Recommendation::getCode).toList();
        assertTrue(codes.contains("DEPOSIT_INSURANCE_LIMIT"), codes.toString()); // 7L at HDFC (case/space-insensitive)
        assertTrue(codes.contains("UNDERWEIGHT_GOLD"), codes.toString());
        assertTrue(codes.contains("OVERWEIGHT_DEBT"), codes.toString());
        assertTrue(codes.contains("GOAL_SHORTFALL"), codes.toString());
        assertTrue(codes.contains("DEPLOY_IDLE_CASH"), codes.toString());
        assertTrue(codes.contains("MATURING_SOON"), codes.toString());
        assertFalse(codes.contains("BUILD_EMERGENCY_FUND"));
        assertFalse(codes.contains("UNDERWEIGHT_EQUITY")); // 62.5% vs 67% is inside the 5% band

        for (int i = 1; i < recs.size(); i++) {
            assertTrue(recs.get(i - 1).getSeverity().compareTo(recs.get(i).getSeverity()) <= 0);
        }
    }

    @Test
    void surplusPlanFollowsTheWaterfallAndUsesEveryRupee() {
        SurplusPlan plan = new SurplusPlanner().plan(ctx);
        List<SurplusAllocation> items = plan.getAllocations();
        assertEquals("Prepay high-interest debt", items.get(0).getPurpose());
        assertEquals(50_000, items.get(0).getMonthlyAmount().doubleValue(), 0.01);
        assertTrue(items.get(1).getPurpose().startsWith("Goal: House"));
        double total = items.stream().mapToDouble(i -> i.getMonthlyAmount().doubleValue()).sum();
        assertEquals(150_000, total, 1.0);
    }

    @Test
    void goalSipActuallyReachesTheInflatedTarget() {
        GoalProgress g = ctx.getGoalProgress().get(0);
        assertFalse(g.getOnTrack());
        assertEquals(5_000_000 * Math.pow(1.06, 5), g.getInflatedTarget().doubleValue(), 2_000);
        long months = FinanceMath.months(TODAY, g.getTargetDate());
        double reached = FinanceMath.futureValueOfSip(g.getRequiredMonthlyInvestment().doubleValue(), g.getAssumedReturnPercent(), months);
        assertEquals(g.getInflatedTarget().doubleValue(), reached, 5.0);
    }

    @Test
    void projectionStartsAtTodayAndGrows() {
        List<ProjectionPoint> points = new ProjectionEngine().project(ctx, 10);
        assertEquals(11, points.size());
        assertEquals(1_650_000, points.get(0).getProjectedNetWorth().doubleValue(), 0.01);
        for (int i = 1; i < points.size(); i++) {
            assertTrue(points.get(i).getProjectedNetWorth().compareTo(points.get(i - 1).getProjectedNetWorth()) > 0);
        }
        // Contributions alone over 10 years: 1.5L x 120 months
        assertEquals(18_000_000, points.get(10).getCumulativeContributions().doubleValue(), 1.0);
    }

    @Test
    void allocationSlicesShowDrift() {
        List<AllocationSlice> slices = ALLOCATION.slices(ctx);
        AllocationSlice gold = slices.stream().filter(s -> s.getAssetClass() == AssetClass.GOLD).findFirst().orElseThrow();
        assertEquals(0, gold.getPercentOfPortfolio());
        assertEquals(-10, gold.getDriftPercent());
    }

    @Test
    void emptyUserGetsOnboardingNudgesOnly() {
        WealthContext empty = CONTEXT.build(USER, TODAY, null, List.of(), List.of(), List.of(), List.of());
        List<String> codes = RECOMMENDATIONS.evaluate(empty).stream().map(Recommendation::getCode).toList();
        assertEquals(List.of("COMPLETE_PROFILE", "ADD_INCOME_SOURCES"), codes);
        assertEquals("NOT_CONFIGURED", empty.getEmergencyFund().getStatus());
        assertEquals(0, new SurplusPlanner().plan(empty).getAllocations().size());
    }

    @Test
    void overweightLockedInDebtIsNotToldToSell() {
        Asset epf = asset("EPF", AssetType.EPF, 2_000_000);
        WealthContext c = CONTEXT.build(USER, TODAY, profile(33, RiskAppetite.MODERATE, 50_000.0),
                List.of(epf, fund("Index", MutualFundCategory.INDEX_FUND, 100_000, 100_000)),
                List.of(), List.of(income("Salary", 200_000, Frequency.MONTHLY)), List.of());
        Recommendation debt = RECOMMENDATIONS.evaluate(c).stream()
                .filter(r -> r.getCode().equals("OVERWEIGHT_DEBT")).findFirst().orElseThrow();
        assertTrue(debt.getMessage().contains("locked in"), debt.getMessage());
    }
}
