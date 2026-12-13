package com.abhi.saarthi.wealth.mappers;

import com.abhi.saarthi.wealth.dto.IncomeSourceDTO;
import com.abhi.saarthi.wealth.entities.IncomeSource;
import com.abhi.saarthi.wealth.util.KeyGeneratorUtil;
import org.mapstruct.*;

@Mapper(config = MapperConfigDefaults.class, imports = KeyGeneratorUtil.class)
public interface IncomeSourceMapper extends EntityMapper<IncomeSource, IncomeSourceDTO> {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "uuid", expression = "java(KeyGeneratorUtil.uuid())")
    @Mapping(target = "refId", expression = "java(KeyGeneratorUtil.refId())")
    @Mapping(target = "status", constant = "1")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "lastUpdatedAt", ignore = true)
    IncomeSource toEntity(IncomeSourceDTO dto);

    @Mapping(target = "status", expression = "java(com.abhi.saarthi.wealth.constants.Status.ApplicationStatus.getStatusStr(entity.getStatus()))")
    IncomeSourceDTO toDTO(IncomeSource entity);

    /** Copies only non-null fields; identity, owner and audit columns are never overwritten. */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "uuid", ignore = true)
    @Mapping(target = "refId", ignore = true)
    @Mapping(target = "username", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "lastUpdatedAt", ignore = true)
    void updateEntity(IncomeSourceDTO dto, @MappingTarget IncomeSource entity);
}
