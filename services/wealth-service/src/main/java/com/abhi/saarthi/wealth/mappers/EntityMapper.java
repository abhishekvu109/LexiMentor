package com.abhi.saarthi.wealth.mappers;

public interface EntityMapper<E, D> {
    E toEntity(D dto);

    D toDTO(E entity);

    void updateEntity(D dto, E entity);
}
