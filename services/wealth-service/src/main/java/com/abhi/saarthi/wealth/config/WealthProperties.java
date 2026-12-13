package com.abhi.saarthi.wealth.config;

import com.abhi.saarthi.wealth.constants.AssetClass;
import com.abhi.saarthi.wealth.constants.RiskAppetite;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.EnumMap;
import java.util.Map;

/**
 * All advisor assumptions in one place (bound from {@code wealth.advisor.*}).
 * Defaults here mirror application.yaml so engines also work in plain unit tests.
 */
@Data
@ConfigurationProperties(prefix = "wealth.advisor")
public class WealthProperties {
    private int equityBase = 100;
    private int equityMinPercent = 20;
    private int equityMaxPercent = 80;
    private Map<RiskAppetite, Integer> riskAdjustment = new EnumMap<>(Map.of(
            RiskAppetite.CONSERVATIVE, -15,
            RiskAppetite.MODERATE, 0,
            RiskAppetite.AGGRESSIVE, 15));
    private int goldTargetPercent = 10;
    private int defaultAge = 35;
    private double rebalanceBandPercent = 5;
    private int defaultEmergencyFundMonths = 6;
    private double idleCashMultiplier = 1.5;
    private double highInterestDebtRate = 12;
    private double maxEmiToIncomePercent = 40;
    private double depositInsuranceLimit = 500_000;
    private double singleStockConcentrationPercent = 10;
    private double alternativeCapPercent = 5;
    private int maturityAlertDays = 45;
    private double defaultInflationPercent = 6;
    private Map<AssetClass, Double> expectedReturn = new EnumMap<>(Map.of(
            AssetClass.EQUITY, 11.0,
            AssetClass.DEBT, 7.0,
            AssetClass.GOLD, 8.0,
            AssetClass.CASH, 3.5,
            AssetClass.REAL_ESTATE, 6.0,
            AssetClass.ALTERNATIVE, 0.0));

    public double expectedReturnOf(AssetClass assetClass) {
        return expectedReturn.getOrDefault(assetClass, 0.0);
    }

    public int riskAdjustmentOf(RiskAppetite appetite) {
        return riskAdjustment.getOrDefault(appetite == null ? RiskAppetite.MODERATE : appetite, 0);
    }
}
