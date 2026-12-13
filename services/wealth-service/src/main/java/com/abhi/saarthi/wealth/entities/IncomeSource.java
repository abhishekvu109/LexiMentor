package com.abhi.saarthi.wealth.entities;

import com.abhi.saarthi.wealth.constants.Currency;
import com.abhi.saarthi.wealth.constants.Frequency;
import com.abhi.saarthi.wealth.constants.IncomeType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * A recurring (or one-off) source of income: salary, rent, freelance work, dividends.
 * Individual credits are logged in cashflow-service; this is the standing definition used for planning.
 */
@Getter
@Setter
@Entity
@Table(name = "income_source", indexes = @Index(name = "idx_income_username", columnList = "username"))
public class IncomeSource extends BaseEntity {
    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private IncomeType incomeType;

    /** Amount received per occurrence. */
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private Frequency frequency;

    /** True when {@link #amount} is take-home (after tax/deductions). */
    private boolean postTax = true;

    /** Expected annual growth (hike), used in projections. */
    private Double expectedAnnualGrowthPercent;

    private LocalDate startDate;
    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    @Column(length = 8)
    private Currency currency = Currency.INR;

    private String notes;
}
