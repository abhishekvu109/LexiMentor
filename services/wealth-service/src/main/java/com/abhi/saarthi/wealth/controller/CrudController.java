package com.abhi.saarthi.wealth.controller;

import com.abhi.saarthi.wealth.constants.ApplicationConstants;
import com.abhi.saarthi.wealth.model.ResponseEntityBuilder;
import com.abhi.saarthi.wealth.model.RestApiResponse;
import com.abhi.saarthi.wealth.model.SearchFilter;
import com.abhi.saarthi.wealth.service.WealthCrudService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Same endpoint shape as cashflow-service: list bodies for add/update/delete, POST /search, GET /{refId}.
 */
public abstract class CrudController<D> {

    protected abstract WealthCrudService<D> service();

    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<RestApiResponse> add(@RequestBody List<D> request) {
        return ResponseEntityBuilder.getBuilder(HttpStatus.CREATED).successResponse(ApplicationConstants.REQUEST_SUCCESS_DESCRIPTION, service().add(request));
    }

    @PutMapping(produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<RestApiResponse> update(@RequestBody List<D> request) {
        return ResponseEntityBuilder.getBuilder(HttpStatus.OK).successResponse(ApplicationConstants.REQUEST_SUCCESS_DESCRIPTION, service().update(request));
    }

    @DeleteMapping(produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<RestApiResponse> delete(@RequestBody List<D> request) {
        service().delete(request);
        return ResponseEntityBuilder.getBuilder(HttpStatus.OK).successResponse(ApplicationConstants.REQUEST_SUCCESS_DESCRIPTION,
                String.format("Successfully deleted %d record(s).", request.size()));
    }

    @PostMapping(value = "/search", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<RestApiResponse> search(@RequestBody SearchFilter filter) {
        return ResponseEntityBuilder.getBuilder(HttpStatus.OK).successResponse(ApplicationConstants.REQUEST_SUCCESS_DESCRIPTION, service().search(filter));
    }

    @GetMapping(value = "/{refId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<RestApiResponse> get(@PathVariable String refId) {
        return ResponseEntityBuilder.getBuilder(HttpStatus.OK).successResponse(ApplicationConstants.REQUEST_SUCCESS_DESCRIPTION, service().findByRefId(Long.parseLong(refId)));
    }
}
