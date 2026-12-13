package com.abhi.saarthi.wealth.service.impl;

import com.abhi.saarthi.wealth.constants.AssetType;
import com.abhi.saarthi.wealth.dto.AssetDTO;
import com.abhi.saarthi.wealth.dto.ValuationUpdateDTO;
import com.abhi.saarthi.wealth.entities.Asset;
import com.abhi.saarthi.wealth.exceptions.entities.InvalidDTOException;
import com.abhi.saarthi.wealth.exceptions.entities.ServerException;
import com.abhi.saarthi.wealth.mappers.AssetMapper;
import com.abhi.saarthi.wealth.mappers.EntityMapper;
import com.abhi.saarthi.wealth.model.SearchFilter;
import com.abhi.saarthi.wealth.repository.AssetRepository;
import com.abhi.saarthi.wealth.repository.FinancialGoalRepository;
import com.abhi.saarthi.wealth.service.AssetService;
import com.abhi.saarthi.wealth.service.engine.ValuationEngine;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AssetServiceImpl extends AbstractCrudService<Asset, AssetDTO> implements AssetService {

    private final AssetRepository assetRepository;
    private final FinancialGoalRepository goalRepository;
    private final AssetMapper assetMapper;
    private final ValuationEngine valuationEngine;
    private final Clock clock;

    @Override protected JpaRepository<Asset, Long> repository() { return assetRepository; }
    @Override protected JpaSpecificationExecutor<Asset> specRepository() { return assetRepository; }
    @Override protected Optional<Asset> findEntity(long refId) { return assetRepository.findByRefId(refId); }
    @Override protected EntityMapper<Asset, AssetDTO> mapper() { return assetMapper; }
    @Override protected String entityName() { return "Asset"; }
    @Override protected String defaultSortBy() { return "createdAt"; }
    @Override protected String typeField() { return "assetType"; }
    @Override protected String institutionField() { return "institution"; }

    @Override
    protected Specification<Asset> extraFilters(Specification<Asset> spec, SearchFilter filter) {
        if (StringUtils.isNotBlank(filter.getGoalRefId())) {
            long goalRefId = Long.parseLong(filter.getGoalRefId());
            return spec.and((root, query, cb) -> cb.equal(root.get("goalRefId"), goalRefId));
        }
        return spec;
    }

    @Override
    protected AssetDTO toDTO(Asset entity) {
        AssetDTO dto = assetMapper.toDTO(entity);
        valuationEngine.enrich(dto, entity, LocalDate.now(clock));
        return dto;
    }

    @Override
    protected void validate(Asset a) {
        require(StringUtils.isNotBlank(a.getName()), "Asset: name is required.");
        require(a.getAssetType() != null, "Asset: assetType is required. One of " + List.of(AssetType.values()));
        require(a.getAssetType() != AssetType.MUTUAL_FUND || a.getMutualFundCategory() != null,
                "Asset: mutualFundCategory is required for MUTUAL_FUND so it can be allocated correctly.");
        require(a.getInvestedAmount() != null || a.getCurrentValue() != null || a.getMonthlyContribution() != null
                        || (a.getUnits() != null && a.getUnitPrice() != null),
                "Asset '" + a.getName() + "': give at least one of investedAmount, currentValue, monthlyContribution or units + unitPrice.");
        require(nonNegative(a.getInvestedAmount()) && nonNegative(a.getCurrentValue()) && nonNegative(a.getMonthlyContribution()),
                "Asset '" + a.getName() + "': amounts cannot be negative.");
        require(a.getInterestRate() == null || (a.getInterestRate() >= 0 && a.getInterestRate() <= 50),
                "Asset '" + a.getName() + "': interestRate must be an annual percentage between 0 and 50.");
        require(a.getEquityPercent() == null || (a.getEquityPercent() >= 0 && a.getEquityPercent() <= 100),
                "Asset '" + a.getName() + "': equityPercent must be between 0 and 100.");
        require(a.getStartDate() == null || a.getMaturityDate() == null || !a.getMaturityDate().isBefore(a.getStartDate()),
                "Asset '" + a.getName() + "': maturityDate is before startDate.");
        if (a.getGoalRefId() != null) {
            goalRepository.findByRefId(a.getGoalRefId())
                    .filter(g -> g.getUsername().equals(a.getUsername()))
                    .orElseThrow(() -> new InvalidDTOException("Asset '" + a.getName() + "': goal " + a.getGoalRefId() + " not found for this user."));
        }
    }

    @Override
    @Transactional
    public List<AssetDTO> updateValuations(List<ValuationUpdateDTO> updates) {
        require(updates != null && !updates.isEmpty(), "Request body must contain at least one valuation.");
        LocalDate today = LocalDate.now(clock);
        List<Asset> assets = updates.stream().map(u -> {
            require(StringUtils.isNotBlank(u.getRefId()), "Valuation: refId is required.");
            Asset asset = assetRepository.findByRefId(Long.parseLong(u.getRefId())).orElseThrow(() ->
                    new ServerException.EntityObjectNotFound("Asset not found for refId : " + u.getRefId()));
            if (u.getUnits() != null) asset.setUnits(u.getUnits());
            if (u.getUnitPrice() != null) asset.setUnitPrice(u.getUnitPrice());
            if (u.getCurrentValue() != null) asset.setCurrentValue(u.getCurrentValue());
            if (u.getAdditionalInvestment() != null) {
                asset.setInvestedAmount(asset.getInvestedAmount() == null ? u.getAdditionalInvestment()
                        : asset.getInvestedAmount().add(u.getAdditionalInvestment()));
            }
            asset.setValuationDate(u.getValuationDate() != null ? u.getValuationDate() : today);
            validate(asset);
            return asset;
        }).toList();
        return assetRepository.saveAll(assets).stream().map(this::toDTO).toList();
    }
}
