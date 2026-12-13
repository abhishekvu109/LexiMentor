package com.abhi.saarthi.wealth.service.impl;

import com.abhi.saarthi.wealth.dto.FinancialGoalDTO;
import com.abhi.saarthi.wealth.entities.Asset;
import com.abhi.saarthi.wealth.entities.FinancialGoal;
import com.abhi.saarthi.wealth.mappers.EntityMapper;
import com.abhi.saarthi.wealth.mappers.FinancialGoalMapper;
import com.abhi.saarthi.wealth.repository.AssetRepository;
import com.abhi.saarthi.wealth.repository.FinancialGoalRepository;
import com.abhi.saarthi.wealth.service.FinancialGoalService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class FinancialGoalServiceImpl extends AbstractCrudService<FinancialGoal, FinancialGoalDTO> implements FinancialGoalService {

    private final FinancialGoalRepository repository;
    private final AssetRepository assetRepository;
    private final FinancialGoalMapper mapper;

    @Override protected JpaRepository<FinancialGoal, Long> repository() { return repository; }
    @Override protected JpaSpecificationExecutor<FinancialGoal> specRepository() { return repository; }
    @Override protected Optional<FinancialGoal> findEntity(long refId) { return repository.findByRefId(refId); }
    @Override protected EntityMapper<FinancialGoal, FinancialGoalDTO> mapper() { return mapper; }
    @Override protected String entityName() { return "FinancialGoal"; }
    @Override protected String defaultSortBy() { return "targetDate"; }
    @Override protected String typeField() { return "priority"; }

    @Override
    protected void validate(FinancialGoal g) {
        require(StringUtils.isNotBlank(g.getName()), "FinancialGoal: name is required.");
        require(g.getTargetAmount() != null && g.getTargetAmount().signum() > 0, "FinancialGoal: targetAmount must be positive.");
        require(g.getTargetDate() != null, "FinancialGoal: targetDate is required.");
        require(g.getInflationPercent() == null || (g.getInflationPercent() >= 0 && g.getInflationPercent() <= 30),
                "FinancialGoal: inflationPercent must be between 0 and 30.");
    }

    /** Deleting a goal un-links its assets instead of leaving dangling references. */
    @Override
    @Transactional
    public void delete(List<FinancialGoalDTO> dtoList) {
        dtoList.forEach(dto -> {
            FinancialGoal goal = load(dto);
            List<Asset> linked = assetRepository.findByGoalRefId(goal.getRefId());
            linked.forEach(a -> a.setGoalRefId(null));
            assetRepository.saveAll(linked);
        });
        super.delete(dtoList);
    }
}
