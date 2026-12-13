package com.abhi.saarthi.wealth.service;

import com.abhi.saarthi.wealth.dto.AssetDTO;
import com.abhi.saarthi.wealth.dto.ValuationUpdateDTO;

import java.util.List;

public interface AssetService extends WealthCrudService<AssetDTO> {
    List<AssetDTO> updateValuations(List<ValuationUpdateDTO> updates);
}
