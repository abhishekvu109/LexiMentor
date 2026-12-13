package com.abhi.saarthi.wealth.constants;

/**
 * Economic exposure of a holding. Allocation, drift and projections are computed per class.
 */
public enum AssetClass {
    EQUITY,
    DEBT,
    GOLD,
    CASH,
    REAL_ESTATE,
    ALTERNATIVE;

    /** Classes that make up the rebalance-able financial portfolio. */
    public boolean isCoreFinancial() {
        return this == EQUITY || this == DEBT || this == GOLD;
    }
}
