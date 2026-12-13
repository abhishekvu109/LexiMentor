package com.abhi.saarthi.wealth.service;

import com.abhi.saarthi.wealth.dto.InvestorProfileDTO;

public interface InvestorProfileService {
    InvestorProfileDTO get(String username);

    /** Creates the profile on first call, then updates non-null fields. */
    InvestorProfileDTO upsert(InvestorProfileDTO dto);
}
