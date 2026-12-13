package com.abhi.saarthi.wealth.dto.dashboard;

import com.abhi.saarthi.wealth.constants.AssetType;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MaturityItem {
    private String refId;
    private String name;
    private String institution;
    private AssetType assetType;
    private LocalDate maturityDate;
    private Long daysToMaturity;
    private BigDecimal maturityValue;
}
