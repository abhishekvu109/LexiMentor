package com.abhi.saarthi.wealth.service.engine;

import com.abhi.saarthi.wealth.constants.AssetClass;
import com.abhi.saarthi.wealth.constants.LiquidityBucket;
import com.abhi.saarthi.wealth.entities.Asset;

import java.util.Map;

/**
 * An asset with its valuation already resolved, so rules never re-compute it.
 */
public record AssetView(Asset asset, double value, Map<AssetClass, Double> exposure,
                        LiquidityBucket liquidity, boolean emergencyEligible) {

    public double amountIn(AssetClass assetClass) {
        return value * exposure.getOrDefault(assetClass, 0.0);
    }

    public String refId() {
        return String.valueOf(asset.getRefId());
    }
}
