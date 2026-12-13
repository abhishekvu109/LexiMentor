package com.abhi.saarthi.wealth.service.impl;

import com.abhi.saarthi.wealth.dto.LiabilityDTO;
import com.abhi.saarthi.wealth.entities.Liability;
import com.abhi.saarthi.wealth.mappers.EntityMapper;
import com.abhi.saarthi.wealth.mappers.LiabilityMapper;
import com.abhi.saarthi.wealth.repository.LiabilityRepository;
import com.abhi.saarthi.wealth.service.LiabilityService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class LiabilityServiceImpl extends AbstractCrudService<Liability, LiabilityDTO> implements LiabilityService {

    private final LiabilityRepository repository;
    private final LiabilityMapper mapper;

    @Override protected JpaRepository<Liability, Long> repository() { return repository; }
    @Override protected JpaSpecificationExecutor<Liability> specRepository() { return repository; }
    @Override protected Optional<Liability> findEntity(long refId) { return repository.findByRefId(refId); }
    @Override protected EntityMapper<Liability, LiabilityDTO> mapper() { return mapper; }
    @Override protected String entityName() { return "Liability"; }
    @Override protected String defaultSortBy() { return "outstandingAmount"; }
    @Override protected String typeField() { return "liabilityType"; }
    @Override protected String institutionField() { return "lender"; }

    @Override
    protected void validate(Liability l) {
        require(StringUtils.isNotBlank(l.getName()), "Liability: name is required.");
        require(l.getLiabilityType() != null, "Liability: liabilityType is required.");
        require(l.getOutstandingAmount() != null && l.getOutstandingAmount().signum() >= 0, "Liability: outstandingAmount is required and cannot be negative.");
        require(nonNegative(l.getEmi()) && nonNegative(l.getPrincipal()), "Liability: amounts cannot be negative.");
        require(l.getInterestRate() == null || (l.getInterestRate() >= 0 && l.getInterestRate() <= 60),
                "Liability: interestRate must be an annual percentage between 0 and 60.");
    }
}
