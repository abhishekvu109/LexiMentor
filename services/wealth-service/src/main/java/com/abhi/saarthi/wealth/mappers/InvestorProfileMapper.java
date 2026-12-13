package com.abhi.saarthi.wealth.mappers;

import com.abhi.saarthi.wealth.dto.InvestorProfileDTO;
import com.abhi.saarthi.wealth.entities.InvestorProfile;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(config = MapperConfigDefaults.class)
public interface InvestorProfileMapper {
    InvestorProfileDTO toDTO(InvestorProfile entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "uuid", ignore = true)
    @Mapping(target = "refId", ignore = true)
    @Mapping(target = "username", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "lastUpdatedAt", ignore = true)
    void updateEntity(InvestorProfileDTO dto, @MappingTarget InvestorProfile entity);
}
