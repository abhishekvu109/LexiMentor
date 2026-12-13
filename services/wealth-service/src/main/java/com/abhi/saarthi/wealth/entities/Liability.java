package com.abhi.saarthi.wealth.entities;

import com.abhi.saarthi.wealth.constants.LiabilityType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Money you owe. Needed for a true net worth and for the "pay this off before investing" rule.
 */
@Getter
@Setter
@Entity
@Table(name = "liability", indexes = @Index(name = "idx_liability_username", columnList = "username"))
public class Liability extends BaseEntity {
    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private LiabilityType liabilityType;

    private String lender;

    @Column(precision = 19, scale = 2)
    private BigDecimal principal;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal outstandingAmount;

    /** Annual interest rate in percent. */
    private Double interestRate;

    @Column(precision = 19, scale = 2)
    private BigDecimal emi;

    private LocalDate startDate;
    private LocalDate endDate;
    private String notes;
}
