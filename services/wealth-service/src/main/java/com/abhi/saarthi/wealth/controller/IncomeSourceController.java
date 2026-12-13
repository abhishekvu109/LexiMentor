package com.abhi.saarthi.wealth.controller;

import com.abhi.saarthi.wealth.dto.IncomeSourceDTO;
import com.abhi.saarthi.wealth.service.IncomeSourceService;
import com.abhi.saarthi.wealth.service.WealthCrudService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/wealth/incomes/income")
public class IncomeSourceController extends CrudController<IncomeSourceDTO> {
    private final IncomeSourceService delegate;

    @Override
    protected WealthCrudService<IncomeSourceDTO> service() {
        return delegate;
    }
}
