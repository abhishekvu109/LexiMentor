package com.abhi.saarthi.wealth.service.engine;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Pure time-value-of-money helpers. Rates are annual percentages (e.g. 7.1 for 7.1%).
 */
public final class FinanceMath {

    private FinanceMath() {
    }

    public static double years(LocalDate from, LocalDate to) {
        if (from == null || to == null || !to.isAfter(from)) {
            return 0;
        }
        return ChronoUnit.DAYS.between(from, to) / 365.25;
    }

    public static long months(LocalDate from, LocalDate to) {
        if (from == null || to == null || !to.isAfter(from)) {
            return 0;
        }
        return ChronoUnit.MONTHS.between(from, to);
    }

    /** Principal grown for {@code years}; {@code timesPerYear == 0} means simple interest. */
    public static double compound(double principal, double annualRatePct, int timesPerYear, double years) {
        double r = annualRatePct / 100.0;
        if (years <= 0) {
            return principal;
        }
        if (timesPerYear <= 0) {
            return principal * (1 + r * years);
        }
        return principal * Math.pow(1 + r / timesPerYear, timesPerYear * years);
    }

    /** Effective monthly rate equivalent to an annual compounded return. */
    public static double monthlyRate(double annualRatePct) {
        return Math.pow(1 + annualRatePct / 100.0, 1.0 / 12) - 1;
    }

    /** Future value of {@code monthly} invested at the start of each month for {@code months} (SIP convention). */
    public static double futureValueOfSip(double monthly, double annualRatePct, long months) {
        if (monthly <= 0 || months <= 0) {
            return 0;
        }
        double i = monthlyRate(annualRatePct);
        if (i == 0) {
            return monthly * months;
        }
        return monthly * ((Math.pow(1 + i, months) - 1) / i) * (1 + i);
    }

    /** Lump sum grown at an annual return over whole months. */
    public static double futureValue(double presentValue, double annualRatePct, long months) {
        return presentValue * Math.pow(1 + monthlyRate(annualRatePct), months);
    }

    /**
     * Monthly SIP needed so that {@code presentValue} plus the SIP reaches {@code target} in {@code months}.
     * Returns 0 when the existing corpus already gets there; returns the full gap when no time is left.
     */
    public static double requiredMonthlyInvestment(double target, double presentValue, double annualRatePct, long months) {
        if (months <= 0) {
            return Math.max(0, target - presentValue);
        }
        double gap = target - futureValue(presentValue, annualRatePct, months);
        if (gap <= 0) {
            return 0;
        }
        double perRupee = futureValueOfSip(1, annualRatePct, months);
        return perRupee == 0 ? gap : gap / perRupee;
    }
}
