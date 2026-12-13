package com.abhi.saarthi.wealth.controller;

import com.abhi.saarthi.wealth.dto.LiabilityDTO;
import com.abhi.saarthi.wealth.service.LiabilityService;
import com.abhi.saarthi.wealth.service.WealthCrudService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/wealth/liabilities/liability")
public class LiabilityController extends CrudController<LiabilityDTO> {
    private final LiabilityService delegate;

    @Override
    protected WealthCrudService<LiabilityDTO> service() {
        return delegate;
    }
}
