package com.abhi.saarthi.wealth.dto;

import com.abhi.saarthi.wealth.constants.LiabilityType;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LiabilityDTO implements WealthDTO {
    private String refId;
    private String uuid;
    private String status;
    private String username;
    private String name;
    private LiabilityType liabilityType;
    private String lender;
    private BigDecimal principal;
    private BigDecimal outstandingAmount;
    private Double interestRate;
    private BigDecimal emi;
    private LocalDate startDate;
    private LocalDate endDate;
    private String notes;
}
