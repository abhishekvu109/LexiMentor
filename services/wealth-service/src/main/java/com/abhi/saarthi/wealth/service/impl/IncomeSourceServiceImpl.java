package com.abhi.saarthi.wealth.service.impl;

import com.abhi.saarthi.wealth.dto.IncomeSourceDTO;
import com.abhi.saarthi.wealth.entities.IncomeSource;
import com.abhi.saarthi.wealth.mappers.EntityMapper;
import com.abhi.saarthi.wealth.mappers.IncomeSourceMapper;
import com.abhi.saarthi.wealth.repository.IncomeSourceRepository;
import com.abhi.saarthi.wealth.service.IncomeSourceService;
import com.abhi.saarthi.wealth.service.engine.WealthContextBuilder;
import com.abhi.saarthi.wealth.util.Money;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class IncomeSourceServiceImpl extends AbstractCrudService<IncomeSource, IncomeSourceDTO> implements IncomeSourceService {

    private final IncomeSourceRepository repository;
    private final IncomeSourceMapper mapper;

    @Override protected JpaRepository<IncomeSource, Long> repository() { return repository; }
    @Override protected JpaSpecificationExecutor<IncomeSource> specRepository() { return repository; }
    @Override protected Optional<IncomeSource> findEntity(long refId) { return repository.findByRefId(refId); }
    @Override protected EntityMapper<IncomeSource, IncomeSourceDTO> mapper() { return mapper; }
    @Override protected String entityName() { return "IncomeSource"; }
    @Override protected String defaultSortBy() { return "amount"; }
    @Override protected String typeField() { return "incomeType"; }

    @Override
    protected IncomeSourceDTO toDTO(IncomeSource entity) {
        IncomeSourceDTO dto = mapper.toDTO(entity);
        dto.setMonthlyEquivalent(Money.of(WealthContextBuilder.monthlyEquivalent(entity)));
        return dto;
    }

    @Override
    protected void validate(IncomeSource i) {
        require(StringUtils.isNotBlank(i.getName()), "IncomeSource: name is required.");
        require(i.getIncomeType() != null, "IncomeSource: incomeType is required.");
        require(i.getFrequency() != null, "IncomeSource: frequency is required.");
        require(i.getAmount() != null && i.getAmount().signum() > 0, "IncomeSource: amount must be positive.");
        require(i.getStartDate() == null || i.getEndDate() == null || !i.getEndDate().isBefore(i.getStartDate()),
                "IncomeSource: endDate is before startDate.");
    }
}
