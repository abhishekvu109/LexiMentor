package com.abhi.saarthi.wealth.constants;

import java.util.EnumMap;
import java.util.Map;

/**
 * SEBI-style mutual fund categories with an approximate look-through exposure.
 * Hybrid exposures are typical mandates, not exact; set {@code equityPercent} on the
 * asset when you know the fund's actual split.
 */
public enum MutualFundCategory {
    EQUITY_LARGE_CAP(1.0, 0, 0, 0),
    EQUITY_MID_CAP(1.0, 0, 0, 0),
    EQUITY_SMALL_CAP(1.0, 0, 0, 0),
    EQUITY_FLEXI_CAP(1.0, 0, 0, 0),
    ELSS(1.0, 0, 0, 0),
    INDEX_FUND(1.0, 0, 0, 0),
    SECTORAL_THEMATIC(1.0, 0, 0, 0),
    INTERNATIONAL(1.0, 0, 0, 0),
    HYBRID_AGGRESSIVE(0.75, 0.25, 0, 0),
    HYBRID_BALANCED_ADVANTAGE(0.5, 0.5, 0, 0),
    HYBRID_CONSERVATIVE(0.2, 0.8, 0, 0),
    MULTI_ASSET(0.5, 0.3, 0.2, 0),
    ARBITRAGE(0, 1.0, 0, 0),
    DEBT_SHORT_DURATION(0, 1.0, 0, 0),
    DEBT_CORPORATE_BOND(0, 1.0, 0, 0),
    DEBT_GILT(0, 1.0, 0, 0),
    LIQUID(0, 0, 0, 1.0),
    OVERNIGHT(0, 0, 0, 1.0),
    GOLD_FUND(0, 0, 1.0, 0);

    private final double equity;
    private final double debt;
    private final double gold;
    private final double cash;

    MutualFundCategory(double equity, double debt, double gold, double cash) {
        this.equity = equity;
        this.debt = debt;
        this.gold = gold;
        this.cash = cash;
    }

    public Map<AssetClass, Double> exposure() {
        Map<AssetClass, Double> map = new EnumMap<>(AssetClass.class);
        if (equity > 0) map.put(AssetClass.EQUITY, equity);
        if (debt > 0) map.put(AssetClass.DEBT, debt);
        if (gold > 0) map.put(AssetClass.GOLD, gold);
        if (cash > 0) map.put(AssetClass.CASH, cash);
        return map;
    }

    public boolean isCashLike() {
        return this == LIQUID || this == OVERNIGHT;
    }

    public boolean isHybrid() {
        return equity > 0 && equity < 1.0;
    }
}
