package com.abhi.saarthi.wealth.model;

import com.abhi.saarthi.wealth.constants.ApplicationConstants;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@RequiredArgsConstructor
public class ResponseEntityBuilder {
    private final HttpStatus httpStatus;

    public static ResponseEntityBuilder getBuilder(HttpStatus httpStatus) {
        return new ResponseEntityBuilder(httpStatus);
    }

    public ResponseEntity<RestApiResponse> successResponse(String message, Object result) {
        return successResponse(ApplicationConstants.REQUEST_SUCCESS_CODE, message, result);
    }

    public ResponseEntity<RestApiResponse> successResponse(String code, String message, Object result) {
        return new ResponseEntity<>(RestApiResponse.buildSuccessResponse(code, message, result), httpStatus);
    }

    public ResponseEntity<RestApiResponse> errorResponse(String code, String message) {
        return new ResponseEntity<>(RestApiResponse.buildFailureResponse(code, message), httpStatus);
    }
}
