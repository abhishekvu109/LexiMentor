package com.abhi.saarthi.wealth.engine;

import com.abhi.saarthi.wealth.constants.*;
import com.abhi.saarthi.wealth.entities.Asset;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Map;

import static com.abhi.saarthi.wealth.engine.TestData.*;
import static org.junit.jupiter.api.Assertions.*;

class ValuationEngineTest {

    @Test
    void fdValueAccruesFromStartDateWhenNoBalanceGiven() {
        Asset fd = asset("SBI FD", AssetType.FIXED_DEPOSIT, 100_000);
        fd.setInterestRate(7.0);
        fd.setStartDate(TODAY.minusYears(1));
        fd.setMaturityDate(TODAY.plusYears(1));
        double value = VALUATION.effectiveValue(fd, TODAY);
        assertEquals(107_185, value, 30); // ~1 year at 7% quarterly (365 vs 365.25 days)
        assertEquals(114_888, VALUATION.maturityValue(fd), 50);
    }

    @Test
    void maturedFdStopsAccruing() {
        Asset fd = asset("Old FD", AssetType.FIXED_DEPOSIT, 100_000);
        fd.setInterestRate(7.0);
        fd.setStartDate(TODAY.minusYears(3));
        fd.setMaturityDate(TODAY.minusYears(2));
        assertEquals(VALUATION.maturityValue(fd), VALUATION.effectiveValue(fd, TODAY), 0.001);
    }

    @Test
    void recurringDepositCountsEveryInstalment() {
        Asset rd = asset("RD", AssetType.RECURRING_DEPOSIT, 12_000);
        rd.setMonthlyContribution(BigDecimal.valueOf(1_000));
        rd.setInterestRate(0.0);
        rd.setStartDate(TODAY.minusMonths(11));
        assertEquals(12_000, VALUATION.effectiveValue(rd, TODAY), 0.001);
    }

    @Test
    void unitsTimesNavWinsOverStoredValue() {
        Asset mf = fund("Index fund", MutualFundCategory.INDEX_FUND, 50_000, 1);
        mf.setUnits(250.0);
        mf.setUnitPrice(240.0);
        assertEquals(60_000, VALUATION.effectiveValue(mf, TODAY), 0.001);
    }

    @Test
    void exposureLooksThroughHybridsAndNps() {
        Map<AssetClass, Double> hybrid = VALUATION.exposure(fund("BAF", MutualFundCategory.HYBRID_BALANCED_ADVANTAGE, 1, 1));
        assertEquals(0.5, hybrid.get(AssetClass.EQUITY));
        assertEquals(0.5, hybrid.get(AssetClass.DEBT));

        Asset nps = asset("NPS Tier 1", AssetType.NPS, 1);
        assertEquals(0.5, VALUATION.exposure(nps).get(AssetClass.EQUITY));
        nps.setEquityPercent(75.0);
        assertEquals(0.75, VALUATION.exposure(nps).get(AssetClass.EQUITY));
        assertEquals(0.25, VALUATION.exposure(nps).get(AssetClass.DEBT), 1e-9);

        assertEquals(Map.of(AssetClass.CASH, 1.0), VALUATION.exposure(fund("Liquid", MutualFundCategory.LIQUID, 1, 1)));
    }

    @Test
    void elssIsLockedForThreeYears() {
        Asset elss = fund("ELSS", MutualFundCategory.ELSS, 1, 1);
        elss.setStartDate(TODAY.minusYears(2));
        assertEquals(LiquidityBucket.LOCKED_IN, VALUATION.liquidity(elss, TODAY));
        elss.setStartDate(TODAY.minusYears(4));
        assertEquals(LiquidityBucket.WITHIN_A_WEEK, VALUATION.liquidity(elss, TODAY));
    }

    @Test
    void emergencyEligibility() {
        assertTrue(VALUATION.isEmergencyEligible(asset("Savings", AssetType.SAVINGS_ACCOUNT, 1)));
        assertTrue(VALUATION.isEmergencyEligible(fund("Liquid", MutualFundCategory.LIQUID, 1, 1)));
        assertFalse(VALUATION.isEmergencyEligible(fund("Flexi", MutualFundCategory.EQUITY_FLEXI_CAP, 1, 1)));
        assertFalse(VALUATION.isEmergencyEligible(asset("PPF", AssetType.PPF, 1)));
    }
}
