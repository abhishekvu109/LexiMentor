package com.abhi.saarthi.wealth.service.engine;

import com.abhi.saarthi.wealth.constants.AssetClass;

import java.util.List;

/**
 * Generic instrument categories suggested for each job. Deliberately categories, never specific funds.
 */
public final class Instruments {
    public static final List<String> EMERGENCY = List.of("Sweep-in / auto-sweep FD", "Liquid or overnight mutual fund", "Savings account");
    public static final List<String> SHORT_HORIZON = List.of("Fixed or recurring deposit", "Liquid / short-duration debt fund");
    public static final List<String> MEDIUM_HORIZON = List.of("Balanced-advantage or conservative hybrid fund", "Short-duration / corporate-bond debt fund");
    public static final List<String> LONG_HORIZON = List.of("Nifty 50 / Nifty 500 index fund via SIP", "Flexi-cap equity fund", "PPF / NPS for the debt leg");

    private Instruments() {
    }

    public static List<String> forClass(AssetClass assetClass) {
        return switch (assetClass) {
            case EQUITY -> List.of("Nifty 50 / Nifty 500 index fund", "Flexi-cap equity fund");
            case DEBT -> List.of("PPF / EPF-VPF", "Short-duration or corporate-bond debt fund", "Fixed deposit");
            case GOLD -> List.of("Gold ETF", "Gold mutual fund");
            case CASH -> EMERGENCY;
            default -> List.of();
        };
    }

    public static List<String> forHorizon(double years) {
        if (years < 3) return SHORT_HORIZON;
        if (years < 7) return MEDIUM_HORIZON;
        return LONG_HORIZON;
    }
}
