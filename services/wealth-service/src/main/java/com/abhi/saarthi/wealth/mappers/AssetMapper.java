package com.abhi.saarthi.wealth.mappers;

import com.abhi.saarthi.wealth.dto.AssetDTO;
import com.abhi.saarthi.wealth.entities.Asset;
import com.abhi.saarthi.wealth.util.KeyGeneratorUtil;
import org.mapstruct.*;

@Mapper(config = MapperConfigDefaults.class, imports = KeyGeneratorUtil.class)
public interface AssetMapper extends EntityMapper<Asset, AssetDTO> {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "uuid", expression = "java(KeyGeneratorUtil.uuid())")
    @Mapping(target = "refId", expression = "java(KeyGeneratorUtil.refId())")
    @Mapping(target = "status", constant = "1")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "lastUpdatedAt", ignore = true)
    Asset toEntity(AssetDTO dto);

    @Mapping(target = "status", expression = "java(com.abhi.saarthi.wealth.constants.Status.ApplicationStatus.getStatusStr(entity.getStatus()))")
    AssetDTO toDTO(Asset entity);

    /** Copies only non-null fields; identity, owner and audit columns are never overwritten. */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "uuid", ignore = true)
    @Mapping(target = "refId", ignore = true)
    @Mapping(target = "username", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "lastUpdatedAt", ignore = true)
    void updateEntity(AssetDTO dto, @MappingTarget Asset entity);
}
