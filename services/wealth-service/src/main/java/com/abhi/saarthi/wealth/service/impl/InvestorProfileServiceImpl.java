package com.abhi.saarthi.wealth.service.impl;

import com.abhi.saarthi.wealth.dto.InvestorProfileDTO;
import com.abhi.saarthi.wealth.entities.InvestorProfile;
import com.abhi.saarthi.wealth.exceptions.entities.InvalidDTOException;
import com.abhi.saarthi.wealth.exceptions.entities.ServerException;
import com.abhi.saarthi.wealth.mappers.InvestorProfileMapper;
import com.abhi.saarthi.wealth.repository.InvestorProfileRepository;
import com.abhi.saarthi.wealth.service.InvestorProfileService;
import com.abhi.saarthi.wealth.util.KeyGeneratorUtil;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class InvestorProfileServiceImpl implements InvestorProfileService {

    private final InvestorProfileRepository repository;
    private final InvestorProfileMapper mapper;
    private final Clock clock;

    @Override
    @Transactional(readOnly = true)
    public InvestorProfileDTO get(String username) {
        return mapper.toDTO(repository.findByUsername(username).orElseThrow(() ->
                new ServerException.EntityObjectNotFound("No investor profile for " + username)));
    }

    @Override
    @Transactional
    public InvestorProfileDTO upsert(InvestorProfileDTO dto) {
        if (dto == null || StringUtils.isBlank(dto.getUsername())) {
            throw new InvalidDTOException("InvestorProfile: username is required.");
        }
        String username = dto.getUsername().trim();
        InvestorProfile profile = repository.findByUsername(username).orElseGet(() -> {
            InvestorProfile p = new InvestorProfile();
            p.setUsername(username);
            p.setUuid(KeyGeneratorUtil.uuid());
            p.setRefId(KeyGeneratorUtil.refId());
            return p;
        });
        mapper.updateEntity(dto, profile);
        validate(profile);
        return mapper.toDTO(repository.save(profile));
    }

    private void validate(InvestorProfile p) {
        int year = LocalDate.now(clock).getYear();
        check(p.getBirthYear() == null || (p.getBirthYear() > year - 100 && p.getBirthYear() <= year - 18),
                "birthYear looks wrong.");
        check(p.getMonthlyExpenses() == null || p.getMonthlyExpenses().signum() >= 0, "monthlyExpenses cannot be negative.");
        check(p.getEmergencyFundMonths() == null || (p.getEmergencyFundMonths() >= 0 && p.getEmergencyFundMonths() <= 36),
                "emergencyFundMonths must be between 0 and 36.");
        double sum = nz(p.getTargetEquityPercent()) + nz(p.getTargetDebtPercent()) + nz(p.getTargetGoldPercent());
        check(sum <= 100.01, "target allocation percentages add up to more than 100.");
    }

    private static double nz(Double d) {
        return d == null ? 0 : d;
    }

    private static void check(boolean ok, String message) {
        if (!ok) throw new InvalidDTOException("InvestorProfile: " + message);
    }
}
