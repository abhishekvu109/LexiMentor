package com.abhi.saarthi.wealth.service.engine;

import com.abhi.saarthi.wealth.constants.*;
import com.abhi.saarthi.wealth.dto.AssetDTO;
import com.abhi.saarthi.wealth.entities.Asset;
import com.abhi.saarthi.wealth.util.Money;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.EnumMap;
import java.util.Map;

/**
 * Turns a stored asset into numbers: what it is worth today, what it will be worth at maturity,
 * which asset classes it really exposes you to, and how liquid it is.
 */
@Component
public class ValuationEngine {

    private static final double NPS_DEFAULT_EQUITY = 0.5;
    private static final int ELSS_LOCK_IN_YEARS = 3;

    public double effectiveValue(Asset asset, LocalDate today) {
        if (asset.getUnits() != null && asset.getUnitPrice() != null) {
            return asset.getUnits() * asset.getUnitPrice();
        }
        if (asset.getCurrentValue() != null) {
            return asset.getCurrentValue().doubleValue();
        }
        if (canAccrue(asset)) {
            LocalDate until = asset.getMaturityDate() != null && asset.getMaturityDate().isBefore(today)
                    ? asset.getMaturityDate() : today;
            return accrue(asset, until);
        }
        return Money.d(asset.getInvestedAmount());
    }

    /** Projected value on the maturity date for deposits that accrue interest; null otherwise. */
    public Double maturityValue(Asset asset) {
        if (asset.getMaturityDate() == null || !canAccrue(asset)) {
            return null;
        }
        return accrue(asset, asset.getMaturityDate());
    }

    public Long daysToMaturity(Asset asset, LocalDate today) {
        if (asset.getMaturityDate() == null) {
            return null;
        }
        return ChronoUnit.DAYS.between(today, asset.getMaturityDate());
    }

    /** Fraction of the holding's value in each asset class; values sum to 1. */
    public Map<AssetClass, Double> exposure(Asset asset) {
        Map<AssetClass, Double> map = new EnumMap<>(AssetClass.class);
        Double equityOverride = asset.getEquityPercent();
        if (equityOverride != null) {
            double e = Math.max(0, Math.min(100, equityOverride)) / 100.0;
            if (e > 0) map.put(AssetClass.EQUITY, e);
            if (e < 1) map.put(AssetClass.DEBT, 1 - e);
            return map;
        }
        if (asset.getAssetType() == AssetType.MUTUAL_FUND && asset.getMutualFundCategory() != null) {
            return asset.getMutualFundCategory().exposure();
        }
        if (asset.getAssetType() == AssetType.NPS) {
            map.put(AssetClass.EQUITY, NPS_DEFAULT_EQUITY);
            map.put(AssetClass.DEBT, 1 - NPS_DEFAULT_EQUITY);
            return map;
        }
        map.put(asset.getAssetType().getDefaultAssetClass(), 1.0);
        return map;
    }

    public LiquidityBucket liquidity(Asset asset, LocalDate today) {
        if (asset.getAssetType() == AssetType.MUTUAL_FUND && asset.getMutualFundCategory() != null) {
            MutualFundCategory category = asset.getMutualFundCategory();
            if (category.isCashLike()) {
                return LiquidityBucket.INSTANT;
            }
            if (category == MutualFundCategory.ELSS && asset.getStartDate() != null
                    && asset.getStartDate().plusYears(ELSS_LOCK_IN_YEARS).isAfter(today)) {
                return LiquidityBucket.LOCKED_IN;
            }
            return LiquidityBucket.WITHIN_A_WEEK;
        }
        return asset.getAssetType().getDefaultLiquidity();
    }

    /** Savings, cash, FD/RD and liquid/overnight funds can back an emergency fund. */
    public boolean isEmergencyEligible(Asset asset) {
        if (asset.getAssetType() == AssetType.MUTUAL_FUND) {
            return asset.getMutualFundCategory() != null && asset.getMutualFundCategory().isCashLike();
        }
        return asset.getAssetType().isEmergencyEligible();
    }

    public void enrich(AssetDTO dto, Asset asset, LocalDate today) {
        double value = effectiveValue(asset, today);
        double invested = Money.d(asset.getInvestedAmount());
        dto.setEffectiveValue(Money.of(value));
        if (asset.getInvestedAmount() != null) {
            dto.setUnrealizedGain(Money.of(value - invested));
            dto.setUnrealizedGainPercent(invested == 0 ? null : Money.pct(value - invested, invested));
        }
        dto.setLiquidity(liquidity(asset, today));
        dto.setExposure(exposure(asset));
        Double maturity = maturityValue(asset);
        dto.setMaturityValue(maturity == null ? null : Money.of(maturity));
        dto.setDaysToMaturity(daysToMaturity(asset, today));
    }

    // ------------------------------------------------------------------------------------------

    private boolean canAccrue(Asset asset) {
        return asset.getAssetType().isInterestBearing()
                && asset.getInterestRate() != null
                && asset.getStartDate() != null
                && (asset.getInvestedAmount() != null || asset.getMonthlyContribution() != null);
    }

    private double accrue(Asset asset, LocalDate until) {
        int n = compoundingOf(asset).getTimesPerYear();
        double rate = asset.getInterestRate();
        if (asset.getAssetType() == AssetType.RECURRING_DEPOSIT && asset.getMonthlyContribution() != null) {
            return accrueRecurring(asset.getMonthlyContribution().doubleValue(), rate, n, asset.getStartDate(), until);
        }
        double years = FinanceMath.years(asset.getStartDate(), until);
        return FinanceMath.compound(Money.d(asset.getInvestedAmount()), rate, n, years);
    }

    /** Each RD instalment compounds from its own deposit date. */
    private double accrueRecurring(double instalment, double rate, int n, LocalDate start, LocalDate until) {
        double total = 0;
        for (LocalDate d = start; !d.isAfter(until); d = d.plusMonths(1)) {
            total += FinanceMath.compound(instalment, rate, n, FinanceMath.years(d, until));
        }
        return total;
    }

    private CompoundingFrequency compoundingOf(Asset asset) {
        if (asset.getCompounding() != null) {
            return asset.getCompounding();
        }
        return switch (asset.getAssetType()) {
            // Indian banks compound FD/RD interest quarterly.
            case FIXED_DEPOSIT, RECURRING_DEPOSIT -> CompoundingFrequency.QUARTERLY;
            default -> CompoundingFrequency.YEARLY;
        };
    }
}
