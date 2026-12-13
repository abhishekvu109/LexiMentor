package com.abhi.saarthi.wealth.controller;

import com.abhi.saarthi.wealth.constants.ApplicationConstants;
import com.abhi.saarthi.wealth.dto.AssetDTO;
import com.abhi.saarthi.wealth.dto.ValuationUpdateDTO;
import com.abhi.saarthi.wealth.model.ResponseEntityBuilder;
import com.abhi.saarthi.wealth.model.RestApiResponse;
import com.abhi.saarthi.wealth.service.AssetService;
import com.abhi.saarthi.wealth.service.WealthCrudService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/wealth/assets/asset")
public class AssetController extends CrudController<AssetDTO> {
    private final AssetService assetService;

    @Override
    protected WealthCrudService<AssetDTO> service() {
        return assetService;
    }

    /** Refresh balances / NAVs / units without resending the whole asset. */
    @PatchMapping(value = "/valuations", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<RestApiResponse> updateValuations(@RequestBody List<ValuationUpdateDTO> request) {
        return ResponseEntityBuilder.getBuilder(HttpStatus.OK).successResponse(ApplicationConstants.REQUEST_SUCCESS_DESCRIPTION, assetService.updateValuations(request));
    }
}
