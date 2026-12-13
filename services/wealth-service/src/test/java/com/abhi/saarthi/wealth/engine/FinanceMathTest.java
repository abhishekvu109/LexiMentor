package com.abhi.saarthi.wealth.engine;

import com.abhi.saarthi.wealth.service.engine.FinanceMath;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FinanceMathTest {

    @Test
    void fdCompoundsQuarterly() {
        // 1,00,000 at 7% compounded quarterly for one year
        assertEquals(107_185.90, FinanceMath.compound(100_000, 7, 4, 1), 0.01);
    }

    @Test
    void simpleInterestWhenNoCompounding() {
        assertEquals(107_000, FinanceMath.compound(100_000, 7, 0, 1), 0.001);
    }

    @Test
    void sipAtZeroReturnIsJustTheSum() {
        assertEquals(120_000, FinanceMath.futureValueOfSip(10_000, 0, 12), 0.001);
    }

    @Test
    void requiredSipIsInverseOfSipFutureValue() {
        double fv = FinanceMath.futureValueOfSip(10_000, 12, 120);
        assertEquals(10_000, FinanceMath.requiredMonthlyInvestment(fv, 0, 12, 120), 0.01);
    }

    @Test
    void sipOf10kFor10YearsAt12Percent() {
        // Annuity-due with effective monthly rate: ~22.4 lakh
        assertEquals(2_240_000, FinanceMath.futureValueOfSip(10_000, 12, 120), 5_000);
    }

    @Test
    void noSipNeededWhenCorpusAlreadyGetsThere() {
        assertEquals(0, FinanceMath.requiredMonthlyInvestment(100_000, 100_000, 7, 12));
    }

    @Test
    void wholeGapDueWhenNoTimeLeft() {
        assertEquals(40_000, FinanceMath.requiredMonthlyInvestment(100_000, 60_000, 7, 0));
    }
}
