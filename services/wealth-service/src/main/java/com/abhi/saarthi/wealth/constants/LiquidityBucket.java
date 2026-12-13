package com.abhi.saarthi.wealth.constants;

/**
 * How quickly a holding can be turned into spendable money.
 */
public enum LiquidityBucket {
    /** Same day: savings account, cash, liquid/overnight funds. */
    INSTANT,
    /** A few working days, but the price can move: stocks, most mutual funds, gold. */
    WITHIN_A_WEEK,
    /** Available any time but breaking early costs interest: FD, RD. */
    PENALTY_TO_EXIT,
    /** Locked by rule until a date or event: EPF, PPF, NPS, ELSS inside 3 years. */
    LOCKED_IN,
    /** Takes months to sell: property, unlisted holdings. */
    ILLIQUID
}
