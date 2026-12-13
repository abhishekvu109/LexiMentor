package com.abhi.saarthi.wealth.mappers;

import com.abhi.saarthi.wealth.dto.NetWorthSnapshotDTO;
import com.abhi.saarthi.wealth.entities.NetWorthSnapshot;
import org.mapstruct.Mapper;

@Mapper(config = MapperConfigDefaults.class)
public interface NetWorthSnapshotMapper {
    NetWorthSnapshotDTO toDTO(NetWorthSnapshot entity);
}
