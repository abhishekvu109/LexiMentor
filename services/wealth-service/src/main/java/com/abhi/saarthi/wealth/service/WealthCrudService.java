package com.abhi.saarthi.wealth.service;

import com.abhi.saarthi.wealth.model.SearchFilter;

import java.util.List;

/** Shape shared by every record type, matching the cashflow-service API style. */
public interface WealthCrudService<D> {
    List<D> add(List<D> dtoList);

    List<D> update(List<D> dtoList);

    void delete(List<D> dtoList);

    List<D> search(SearchFilter filter);

    D findByRefId(long refId);
}
