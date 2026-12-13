package com.abhi.saarthi.wealth.exceptions.advice;

import com.abhi.saarthi.wealth.constants.ApplicationConstants;
import com.abhi.saarthi.wealth.exceptions.entities.InvalidDTOException;
import com.abhi.saarthi.wealth.exceptions.entities.ServerException;
import com.abhi.saarthi.wealth.model.ResponseEntityBuilder;
import com.abhi.saarthi.wealth.model.RestApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class AppDtoExceptionAdvice {

    @ExceptionHandler(ServerException.DuplicateEntityObjectFound.class)
    public ResponseEntity<RestApiResponse> duplicateObjectFound(ServerException.DuplicateEntityObjectFound ex) {
        return ResponseEntityBuilder.getBuilder(HttpStatus.CONFLICT).errorResponse(ApplicationConstants.REQUEST_FAILURE_DESCRIPTION,
                String.format("The object already exist in our database. %s", ex.getMessage()));
    }

    @ExceptionHandler(ServerException.EntityObjectNotFound.class)
    public ResponseEntity<RestApiResponse> objectNotFound(ServerException.EntityObjectNotFound ex) {
        return ResponseEntityBuilder.getBuilder(HttpStatus.NOT_FOUND).errorResponse(ApplicationConstants.REQUEST_FAILURE_DESCRIPTION,
                String.format("The object doesn't exist in our database. %s", ex.getMessage()));
    }

    @ExceptionHandler(InvalidDTOException.class)
    public ResponseEntity<RestApiResponse> invalidRequest(InvalidDTOException ex) {
        return ResponseEntityBuilder.getBuilder(HttpStatus.BAD_REQUEST).errorResponse(ApplicationConstants.REQUEST_FAILURE_DESCRIPTION,
                String.format("The request is invalid or some part of the input is incorrect. %s", ex.getMessage()));
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, NumberFormatException.class})
    public ResponseEntity<RestApiResponse> unreadable(Exception ex) {
        return ResponseEntityBuilder.getBuilder(HttpStatus.BAD_REQUEST).errorResponse(ApplicationConstants.REQUEST_FAILURE_DESCRIPTION,
                "Malformed request: " + ex.getMessage());
    }

    @ExceptionHandler(ServerException.InternalError.class)
    public ResponseEntity<RestApiResponse> internalErrorException(ServerException.InternalError ex) {
        log.error("Internal error", ex);
        return ResponseEntityBuilder.getBuilder(HttpStatus.INTERNAL_SERVER_ERROR).errorResponse(ApplicationConstants.REQUEST_FAILURE_DESCRIPTION,
                String.format("Some unexpected event has caused failure. %s", ex.getMessage()));
    }
}
