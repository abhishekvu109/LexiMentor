package com.abhi.saarthi.wealth.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Shared search filter for assets, income sources, liabilities and goals.
 * {@code type} matches the record's type enum name (assetType, incomeType, liabilityType).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SearchFilter {
    private String username;
    private String refId;
    private String status;
    private String type;
    private String institution;
    private String goalRefId;
    private String sortBy;
    private String sortDir;
}
