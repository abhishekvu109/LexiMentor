package com.abhi.saarthi.wealth.engine;

import com.abhi.saarthi.wealth.constants.RiskAppetite;
import com.abhi.saarthi.wealth.dto.dashboard.TargetAllocation;
import com.abhi.saarthi.wealth.entities.InvestorProfile;
import org.junit.jupiter.api.Test;

import static com.abhi.saarthi.wealth.engine.TestData.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

class AllocationEngineTest {

    @Test
    void moderate33YearOld() {
        TargetAllocation t = ALLOCATION.target(profile(33, RiskAppetite.MODERATE, null), TODAY);
        assertEquals(67, t.getEquityPercent());
        assertEquals(10, t.getGoldPercent());
        assertEquals(23, t.getDebtPercent());
    }

    @Test
    void equityIsClamped() {
        assertEquals(80, ALLOCATION.target(profile(25, RiskAppetite.AGGRESSIVE, null), TODAY).getEquityPercent());
        assertEquals(20, ALLOCATION.target(profile(75, RiskAppetite.CONSERVATIVE, null), TODAY).getEquityPercent());
    }

    @Test
    void customTargetOverridesAgeRule() {
        InvestorProfile p = profile(33, RiskAppetite.MODERATE, null);
        p.setTargetEquityPercent(60.0);
        p.setTargetDebtPercent(30.0);
        TargetAllocation t = ALLOCATION.target(p, TODAY);
        assertEquals(60, t.getEquityPercent());
        assertEquals(30, t.getDebtPercent());
        assertEquals(10, t.getGoldPercent());
    }

    @Test
    void noProfileUsesDefaultAge() {
        assertEquals(65, ALLOCATION.target(null, TODAY).getEquityPercent()); // 100 - 35
    }
}
