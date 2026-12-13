package com.abhi.saarthi.wealth.controller;

import com.abhi.saarthi.wealth.dto.FinancialGoalDTO;
import com.abhi.saarthi.wealth.service.FinancialGoalService;
import com.abhi.saarthi.wealth.service.WealthCrudService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/wealth/goals/goal")
public class FinancialGoalController extends CrudController<FinancialGoalDTO> {
    private final FinancialGoalService delegate;

    @Override
    protected WealthCrudService<FinancialGoalDTO> service() {
        return delegate;
    }
}
