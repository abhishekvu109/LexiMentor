package com.abhi.saarthi.wealth.service.impl;

import com.abhi.saarthi.wealth.constants.AssetClass;
import com.abhi.saarthi.wealth.dto.NetWorthSnapshotDTO;
import com.abhi.saarthi.wealth.entities.NetWorthSnapshot;
import com.abhi.saarthi.wealth.exceptions.entities.InvalidDTOException;
import com.abhi.saarthi.wealth.mappers.NetWorthSnapshotMapper;
import com.abhi.saarthi.wealth.repository.NetWorthSnapshotRepository;
import com.abhi.saarthi.wealth.service.SnapshotService;
import com.abhi.saarthi.wealth.service.engine.WealthContext;
import com.abhi.saarthi.wealth.service.engine.WealthContextBuilder;
import com.abhi.saarthi.wealth.util.KeyGeneratorUtil;
import com.abhi.saarthi.wealth.util.Money;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SnapshotServiceImpl implements SnapshotService {

    private final NetWorthSnapshotRepository repository;
    private final NetWorthSnapshotMapper mapper;
    private final WealthContextBuilder contextBuilder;
    private final Clock clock;

    @Override
    @Transactional
    public NetWorthSnapshotDTO capture(String username) {
        if (StringUtils.isBlank(username)) {
            throw new InvalidDTOException("username is required.");
        }
        LocalDate today = LocalDate.now(clock);
        WealthContext ctx = contextBuilder.build(username, today);
        NetWorthSnapshot s = repository.findByUsernameAndSnapshotDate(username, today).orElseGet(() -> {
            NetWorthSnapshot n = new NetWorthSnapshot();
            n.setUsername(username);
            n.setSnapshotDate(today);
            n.setUuid(KeyGeneratorUtil.uuid());
            n.setRefId(KeyGeneratorUtil.refId());
            return n;
        });
        s.setTotalAssets(Money.of(ctx.getTotalAssets()));
        s.setTotalLiabilities(Money.of(ctx.getTotalLiabilities()));
        s.setNetWorth(Money.of(ctx.netWorth()));
        s.setTotalInvested(Money.of(ctx.getTotalInvested()));
        s.setEquity(Money.of(ctx.classTotal(AssetClass.EQUITY)));
        s.setDebt(Money.of(ctx.classTotal(AssetClass.DEBT)));
        s.setGold(Money.of(ctx.classTotal(AssetClass.GOLD)));
        s.setCash(Money.of(ctx.classTotal(AssetClass.CASH)));
        s.setRealEstate(Money.of(ctx.classTotal(AssetClass.REAL_ESTATE)));
        s.setAlternative(Money.of(ctx.classTotal(AssetClass.ALTERNATIVE)));
        return mapper.toDTO(repository.save(s));
    }

    @Override
    @Transactional(readOnly = true)
    public List<NetWorthSnapshotDTO> history(String username, LocalDate from, LocalDate to) {
        LocalDate end = to != null ? to : LocalDate.now(clock);
        LocalDate start = from != null ? from : end.minusYears(5);
        return repository.findByUsernameAndSnapshotDateBetweenOrderBySnapshotDateAsc(username, start, end)
                .stream().map(mapper::toDTO).toList();
    }
}
