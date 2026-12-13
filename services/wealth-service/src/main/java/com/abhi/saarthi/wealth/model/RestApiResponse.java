package com.abhi.saarthi.wealth.model;

import com.abhi.saarthi.wealth.constants.ApplicationConstants;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RestApiResponse {
    private Meta meta;
    private Object data;
    private List<CustomError> errors;

    public static RestApiResponse buildSuccessResponse(String code, String message, Object result) {
        RestApiResponse response = new RestApiResponse();
        response.setMeta(Meta.build(code, message, ApplicationConstants.STATUS_SUCCESS));
        response.setData(result);
        return response;
    }

    public static RestApiResponse buildFailureResponse(String code, String message) {
        RestApiResponse response = new RestApiResponse();
        response.setMeta(Meta.build(code, message, ApplicationConstants.STATUS_FAILURE));
        return response;
    }
}
