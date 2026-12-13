package com.abhi.saarthi.wealth.service.impl;

import com.abhi.saarthi.wealth.constants.Status;
import com.abhi.saarthi.wealth.dto.WealthDTO;
import com.abhi.saarthi.wealth.entities.BaseEntity;
import com.abhi.saarthi.wealth.exceptions.entities.InvalidDTOException;
import com.abhi.saarthi.wealth.exceptions.entities.ServerException;
import com.abhi.saarthi.wealth.mappers.EntityMapper;
import com.abhi.saarthi.wealth.model.SearchFilter;
import com.abhi.saarthi.wealth.service.WealthCrudService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * add / update / delete / search / get for any wealth record. Subclasses supply the repository,
 * mapper, validation and which columns the filter's {@code type} / {@code institution} map to.
 */
public abstract class AbstractCrudService<E extends BaseEntity, D extends WealthDTO> implements WealthCrudService<D> {

    protected abstract JpaRepository<E, Long> repository();

    protected abstract JpaSpecificationExecutor<E> specRepository();

    protected abstract Optional<E> findEntity(long refId);

    protected abstract EntityMapper<E, D> mapper();

    protected abstract String entityName();

    protected abstract String defaultSortBy();

    /** Field matched by {@link SearchFilter#getType()}, or null if not supported. */
    protected String typeField() {
        return null;
    }

    /** Field matched by {@link SearchFilter#getInstitution()}, or null if not supported. */
    protected String institutionField() {
        return null;
    }

    /** Throw InvalidDTOException if the (merged) entity is not valid. */
    protected abstract void validate(E entity);

    /** Hook to add computed, read-only fields. */
    protected D toDTO(E entity) {
        return mapper().toDTO(entity);
    }

    @Override
    @Transactional
    public List<D> add(List<D> dtoList) {
        requireNonEmpty(dtoList);
        List<E> entities = dtoList.stream().map(dto -> {
            if (StringUtils.isBlank(dto.getUsername())) {
                throw new InvalidDTOException(entityName() + ": username is required.");
            }
            E entity = mapper().toEntity(dto);
            entity.setUsername(dto.getUsername().trim());
            validate(entity);
            return entity;
        }).toList();
        return repository().saveAll(entities).stream().map(this::toDTO).toList();
    }

    @Override
    @Transactional
    public List<D> update(List<D> dtoList) {
        requireNonEmpty(dtoList);
        List<E> entities = dtoList.stream().map(dto -> {
            E entity = load(dto);
            mapper().updateEntity(dto, entity);
            if (StringUtils.isNotBlank(dto.getStatus())) {
                entity.setStatus(Status.ApplicationStatus.getStatus(dto.getStatus()));
            }
            validate(entity);
            return entity;
        }).toList();
        return repository().saveAll(entities).stream().map(this::toDTO).toList();
    }

    @Override
    @Transactional
    public void delete(List<D> dtoList) {
        requireNonEmpty(dtoList);
        repository().deleteAll(dtoList.stream().map(this::load).toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<D> search(SearchFilter filter) {
        if (filter == null || StringUtils.isBlank(filter.getUsername())) {
            throw new InvalidDTOException("username is required to search " + entityName() + " records.");
        }
        Specification<E> spec = (root, query, cb) -> cb.equal(root.get("username"), filter.getUsername());
        if (StringUtils.isNotBlank(filter.getRefId())) {
            long refId = Long.parseLong(filter.getRefId());
            spec = spec.and((root, query, cb) -> cb.equal(root.get("refId"), refId));
        }
        if (StringUtils.isNotBlank(filter.getStatus())) {
            int status = Status.ApplicationStatus.getStatus(filter.getStatus());
            spec = spec.and((root, query, cb) -> cb.equal(root.get("status"), status));
        }
        if (StringUtils.isNotBlank(filter.getType()) && typeField() != null) {
            String type = filter.getType().trim().toUpperCase();
            spec = spec.and((root, query, cb) -> cb.equal(root.get(typeField()).as(String.class), type));
        }
        if (StringUtils.isNotBlank(filter.getInstitution()) && institutionField() != null) {
            String like = "%" + filter.getInstitution().trim().toLowerCase() + "%";
            spec = spec.and((root, query, cb) -> cb.like(cb.lower(root.get(institutionField())), like));
        }
        spec = extraFilters(spec, filter);
        String sortBy = StringUtils.defaultIfBlank(filter.getSortBy(), defaultSortBy());
        Sort.Direction dir = Sort.Direction.fromOptionalString(filter.getSortDir()).orElse(Sort.Direction.DESC);
        return specRepository().findAll(spec, Sort.by(dir, sortBy)).stream().map(this::toDTO).toList();
    }

    protected Specification<E> extraFilters(Specification<E> spec, SearchFilter filter) {
        return spec;
    }

    @Override
    @Transactional(readOnly = true)
    public D findByRefId(long refId) {
        return toDTO(findEntity(refId).orElseThrow(() ->
                new ServerException.EntityObjectNotFound(String.format("%s not found for refId : %d", entityName(), refId))));
    }

    protected E load(D dto) {
        if (StringUtils.isBlank(dto.getRefId())) {
            throw new InvalidDTOException(entityName() + ": refId is required.");
        }
        E entity = findEntity(Long.parseLong(dto.getRefId())).orElseThrow(() ->
                new ServerException.EntityObjectNotFound(String.format("%s not found for refId : %s", entityName(), dto.getRefId())));
        if (StringUtils.isNotBlank(dto.getUsername()) && !dto.getUsername().trim().equals(entity.getUsername())) {
            throw new InvalidDTOException(String.format("%s %s does not belong to %s.", entityName(), dto.getRefId(), dto.getUsername()));
        }
        return entity;
    }

    protected static void require(boolean condition, String message) {
        if (!condition) {
            throw new InvalidDTOException(message);
        }
    }

    protected static boolean nonNegative(java.math.BigDecimal value) {
        return value == null || value.signum() >= 0;
    }

    private void requireNonEmpty(List<D> dtoList) {
        if (dtoList == null || dtoList.isEmpty()) {
            throw new InvalidDTOException("Request body must contain at least one " + entityName() + ".");
        }
    }
}
