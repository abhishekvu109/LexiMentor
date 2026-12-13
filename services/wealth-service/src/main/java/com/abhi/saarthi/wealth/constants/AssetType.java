package com.abhi.saarthi.wealth.constants;

/**
 * What kind of holding an asset is. Each type carries sensible defaults for its
 * asset class, liquidity and whether it counts toward the emergency fund.
 */
public enum AssetType {
    SAVINGS_ACCOUNT(AssetClass.CASH, LiquidityBucket.INSTANT, true, true),
    CASH(AssetClass.CASH, LiquidityBucket.INSTANT, true, false),
    FIXED_DEPOSIT(AssetClass.DEBT, LiquidityBucket.PENALTY_TO_EXIT, true, true),
    RECURRING_DEPOSIT(AssetClass.DEBT, LiquidityBucket.PENALTY_TO_EXIT, true, true),
    /** Asset class and liquidity come from {@link MutualFundCategory}. */
    MUTUAL_FUND(AssetClass.EQUITY, LiquidityBucket.WITHIN_A_WEEK, false, false),
    STOCK(AssetClass.EQUITY, LiquidityBucket.WITHIN_A_WEEK, false, false),
    ETF(AssetClass.EQUITY, LiquidityBucket.WITHIN_A_WEEK, false, false),
    BOND(AssetClass.DEBT, LiquidityBucket.WITHIN_A_WEEK, false, false),
    EPF(AssetClass.DEBT, LiquidityBucket.LOCKED_IN, false, false),
    PPF(AssetClass.DEBT, LiquidityBucket.LOCKED_IN, false, false),
    /** Equity share defaults to 50%; set equityPercent to your actual NPS choice. */
    NPS(AssetClass.EQUITY, LiquidityBucket.LOCKED_IN, false, false),
    /** NSC, KVP, SCSS, SSY, post-office schemes. */
    SMALL_SAVINGS_SCHEME(AssetClass.DEBT, LiquidityBucket.LOCKED_IN, false, false),
    SOVEREIGN_GOLD_BOND(AssetClass.GOLD, LiquidityBucket.WITHIN_A_WEEK, false, false),
    PHYSICAL_GOLD(AssetClass.GOLD, LiquidityBucket.WITHIN_A_WEEK, false, false),
    DIGITAL_GOLD(AssetClass.GOLD, LiquidityBucket.WITHIN_A_WEEK, false, false),
    REAL_ESTATE(AssetClass.REAL_ESTATE, LiquidityBucket.ILLIQUID, false, false),
    /** Traditional endowment / money-back policies (surrender value). */
    INSURANCE_SAVINGS_POLICY(AssetClass.DEBT, LiquidityBucket.LOCKED_IN, false, false),
    CRYPTO(AssetClass.ALTERNATIVE, LiquidityBucket.WITHIN_A_WEEK, false, false),
    OTHER(AssetClass.ALTERNATIVE, LiquidityBucket.ILLIQUID, false, false);

    private final AssetClass defaultAssetClass;
    private final LiquidityBucket defaultLiquidity;
    private final boolean emergencyEligible;
    private final boolean bankDeposit;

    AssetType(AssetClass defaultAssetClass, LiquidityBucket defaultLiquidity, boolean emergencyEligible, boolean bankDeposit) {
        this.defaultAssetClass = defaultAssetClass;
        this.defaultLiquidity = defaultLiquidity;
        this.emergencyEligible = emergencyEligible;
        this.bankDeposit = bankDeposit;
    }

    public AssetClass getDefaultAssetClass() {
        return defaultAssetClass;
    }

    public LiquidityBucket getDefaultLiquidity() {
        return defaultLiquidity;
    }

    public boolean isEmergencyEligible() {
        return emergencyEligible;
    }

    /** Covered by DICGC deposit insurance (per bank, per depositor). */
    public boolean isBankDeposit() {
        return bankDeposit;
    }

    /**
     * Types whose value can be derived from principal + rate + dates (cumulative interest).
     * Bonds are excluded: their coupons are usually paid out, so value stays at principal.
     */
    public boolean isInterestBearing() {
        return this == FIXED_DEPOSIT || this == RECURRING_DEPOSIT || this == PPF || this == EPF
                || this == SMALL_SAVINGS_SCHEME;
    }

    public boolean hasMaturity() {
        return this == FIXED_DEPOSIT || this == RECURRING_DEPOSIT || this == BOND
                || this == SMALL_SAVINGS_SCHEME || this == SOVEREIGN_GOLD_BOND || this == INSURANCE_SAVINGS_POLICY;
    }
}
