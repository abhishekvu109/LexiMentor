package com.abhi.saarthi.wealth.entities;

import com.abhi.saarthi.wealth.constants.GoalPriority;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Something the money is for: house down payment, child's education, retirement.
 * Target is in today's rupees; the engine inflates it to the target date.
 */
@Getter
@Setter
@Entity
@Table(name = "financial_goal", indexes = @Index(name = "idx_goal_username", columnList = "username"))
public class FinancialGoal extends BaseEntity {
    @Column(nullable = false)
    private String name;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal targetAmount;

    @Column(nullable = false)
    private LocalDate targetDate;

    @Enumerated(EnumType.STRING)
    @Column(length = 16)
    private GoalPriority priority = GoalPriority.IMPORTANT;

    /** Defaults to wealth.advisor.default-inflation-percent. */
    private Double inflationPercent;

    /** Defaults to a return derived from the goal's horizon. */
    private Double expectedReturnPercent;

    private String notes;
}
