package com.abhi.saarthi.wealth.engine;

import com.abhi.saarthi.wealth.config.WealthProperties;
import com.abhi.saarthi.wealth.constants.*;
import com.abhi.saarthi.wealth.entities.*;
import com.abhi.saarthi.wealth.service.engine.*;
import com.abhi.saarthi.wealth.service.engine.rules.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

/** Builders for engine tests; no Spring context or database needed. */
final class TestData {
    static final LocalDate TODAY = LocalDate.of(2026, 10, 13);
    static final String USER = "abhi";
    private static final AtomicLong IDS = new AtomicLong(1000);

    static final WealthProperties PROPS = new WealthProperties();
    static final ValuationEngine VALUATION = new ValuationEngine();
    static final AllocationEngine ALLOCATION = new AllocationEngine(PROPS);
    static final GoalEngine GOALS = new GoalEngine(PROPS);
    static final WealthContextBuilder CONTEXT = new WealthContextBuilder(null, null, null, null, null,
            VALUATION, ALLOCATION, GOALS, PROPS);
    static final RecommendationEngine RECOMMENDATIONS = new RecommendationEngine(List.of(
            new ProfileMissingRule(), new HighInterestDebtRule(), new EmergencyFundRule(), new CashflowHealthRule(),
            new IdleCashRule(), new AllocationDriftRule(ALLOCATION), new DepositInsuranceRule(), new ConcentrationRule(),
            new MaturityRule(), new GoalShortfallRule()));

    private TestData() {
    }

    static Asset asset(String name, AssetType type, double invested) {
        Asset a = new Asset();
        a.setRefId(IDS.incrementAndGet());
        a.setUsername(USER);
        a.setName(name);
        a.setAssetType(type);
        a.setInvestedAmount(BigDecimal.valueOf(invested));
        return a;
    }

    static Asset fund(String name, MutualFundCategory category, double invested, double current) {
        Asset a = asset(name, AssetType.MUTUAL_FUND, invested);
        a.setMutualFundCategory(category);
        a.setCurrentValue(BigDecimal.valueOf(current));
        return a;
    }

    static Liability loan(String name, LiabilityType type, double outstanding, Double rate, Double emi) {
        Liability l = new Liability();
        l.setRefId(IDS.incrementAndGet());
        l.setUsername(USER);
        l.setName(name);
        l.setLiabilityType(type);
        l.setOutstandingAmount(BigDecimal.valueOf(outstanding));
        l.setInterestRate(rate);
        l.setEmi(emi == null ? null : BigDecimal.valueOf(emi));
        return l;
    }

    static IncomeSource income(String name, double amount, Frequency frequency) {
        IncomeSource i = new IncomeSource();
        i.setRefId(IDS.incrementAndGet());
        i.setUsername(USER);
        i.setName(name);
        i.setIncomeType(IncomeType.SALARY);
        i.setAmount(BigDecimal.valueOf(amount));
        i.setFrequency(frequency);
        return i;
    }

    static FinancialGoal goal(String name, double target, LocalDate date, GoalPriority priority) {
        FinancialGoal g = new FinancialGoal();
        g.setRefId(IDS.incrementAndGet());
        g.setUsername(USER);
        g.setName(name);
        g.setTargetAmount(BigDecimal.valueOf(target));
        g.setTargetDate(date);
        g.setPriority(priority);
        return g;
    }

    static InvestorProfile profile(int age, RiskAppetite appetite, Double monthlyExpenses) {
        InvestorProfile p = new InvestorProfile();
        p.setUsername(USER);
        p.setBirthYear(TODAY.getYear() - age);
        p.setRiskAppetite(appetite);
        p.setMonthlyExpenses(monthlyExpenses == null ? null : BigDecimal.valueOf(monthlyExpenses));
        return p;
    }
}
