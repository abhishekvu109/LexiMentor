package com.abhi.saarthi.wealth.entities;

import com.abhi.saarthi.wealth.constants.RiskAppetite;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * One per user. Feeds the target allocation, emergency-fund size and surplus calculation.
 */
@Getter
@Setter
@Entity
@Table(name = "investor_profile", uniqueConstraints = @UniqueConstraint(name = "uk_profile_username", columnNames = "username"))
public class InvestorProfile extends BaseEntity {
    private Integer birthYear;

    @Enumerated(EnumType.STRING)
    @Column(length = 16)
    private RiskAppetite riskAppetite = RiskAppetite.MODERATE;

    /** Typical monthly household spend (excluding EMIs, which come from liabilities). */
    @Column(precision = 19, scale = 2)
    private BigDecimal monthlyExpenses;

    private Integer emergencyFundMonths;

    private Integer dependents;

    /** Optional explicit target allocation (percent). If equity and debt are both set, they override the age rule. */
    private Double targetEquityPercent;
    private Double targetDebtPercent;
    private Double targetGoldPercent;
}
