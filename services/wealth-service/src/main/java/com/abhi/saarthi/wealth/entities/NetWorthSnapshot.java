package com.abhi.saarthi.wealth.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Point-in-time totals, one row per user per day. Drives the net-worth trend line.
 */
@Getter
@Setter
@Entity
@Table(name = "net_worth_snapshot", uniqueConstraints =
        @UniqueConstraint(name = "uk_snapshot_user_date", columnNames = {"username", "snapshot_date"}))
public class NetWorthSnapshot extends BaseEntity {
    @Column(name = "snapshot_date", nullable = false)
    private LocalDate snapshotDate;

    @Column(precision = 19, scale = 2) private BigDecimal totalAssets;
    @Column(precision = 19, scale = 2) private BigDecimal totalLiabilities;
    @Column(precision = 19, scale = 2) private BigDecimal netWorth;
    @Column(precision = 19, scale = 2) private BigDecimal totalInvested;
    @Column(precision = 19, scale = 2) private BigDecimal equity;
    @Column(precision = 19, scale = 2) private BigDecimal debt;
    @Column(precision = 19, scale = 2) private BigDecimal gold;
    @Column(precision = 19, scale = 2) private BigDecimal cash;
    @Column(precision = 19, scale = 2) private BigDecimal realEstate;
    @Column(precision = 19, scale = 2) private BigDecimal alternative;
}
