package com.abhi.saarthi.wealth.entities;

import com.abhi.saarthi.wealth.constants.AssetType;
import com.abhi.saarthi.wealth.constants.CompoundingFrequency;
import com.abhi.saarthi.wealth.constants.Currency;
import com.abhi.saarthi.wealth.constants.MutualFundCategory;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Anything you own that has a value: a savings balance, an FD, a mutual fund folio, a stock,
 * PPF/EPF/NPS, gold, property. Type-specific fields are optional and only used when relevant.
 * <p>
 * Current value is resolved in this order: units x unitPrice, then currentValue, then (for
 * interest-bearing types) principal grown at interestRate since startDate, then investedAmount.
 */
@Getter
@Setter
@Entity
@Table(name = "asset", indexes = {
        @Index(name = "idx_asset_username", columnList = "username"),
        @Index(name = "idx_asset_goal", columnList = "goal_ref_id")})
public class Asset extends BaseEntity {
    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private AssetType assetType;

    @Enumerated(EnumType.STRING)
    @Column(length = 40)
    private MutualFundCategory mutualFundCategory;

    /** Bank, AMC, broker or registrar, e.g. "HDFC Bank", "Parag Parikh AMC", "Zerodha". */
    private String institution;

    /** Total principal put in so far (cost basis). For RD/SIP this grows with each instalment. */
    @Column(precision = 19, scale = 2)
    private BigDecimal investedAmount;

    /** Latest known market/statement value. Leave empty for FD/RD/PPF to have it computed. */
    @Column(precision = 19, scale = 2)
    private BigDecimal currentValue;

    private LocalDate valuationDate;

    /** Units held (mutual funds, stocks, ETFs, SGB grams). */
    private Double units;

    /** NAV / price per unit on valuationDate. */
    private Double unitPrice;

    /** Annual interest rate in percent (FD, RD, PPF, EPF, bonds, small savings). */
    private Double interestRate;

    @Enumerated(EnumType.STRING)
    @Column(length = 16)
    private CompoundingFrequency compounding;

    private LocalDate startDate;
    private LocalDate maturityDate;

    /** Ongoing SIP / RD instalment / EPF+VPF contribution per month. */
    @Column(precision = 19, scale = 2)
    private BigDecimal monthlyContribution;

    /** Override equity share (0-100) for hybrids, NPS, ULIPs when you know the actual split. */
    private Double equityPercent;

    /** Optional link to a FinancialGoal this asset is earmarked for. */
    @Column(name = "goal_ref_id")
    private Long goalRefId;

    @Enumerated(EnumType.STRING)
    @Column(length = 8)
    private Currency currency = Currency.INR;

    private String notes;
}
