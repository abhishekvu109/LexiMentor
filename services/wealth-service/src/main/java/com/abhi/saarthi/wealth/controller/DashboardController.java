package com.abhi.saarthi.wealth.controller;

import com.abhi.saarthi.wealth.constants.ApplicationConstants;
import com.abhi.saarthi.wealth.model.ResponseEntityBuilder;
import com.abhi.saarthi.wealth.model.RestApiResponse;
import com.abhi.saarthi.wealth.service.WealthDashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * The "wealth map": one call returns everything the UI needs to draw it.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/wealth/dashboard")
public class DashboardController {
    private final WealthDashboardService dashboardService;

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<RestApiResponse> dashboard(@RequestParam String username,
                                                     @RequestParam(defaultValue = "10") int projectionYears) {
        return ok(dashboardService.dashboard(username, projectionYears));
    }

    @GetMapping(value = "/recommendations", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<RestApiResponse> recommendations(@RequestParam String username) {
        return ok(dashboardService.recommendations(username));
    }

    /** Where this month's surplus should go. */
    @GetMapping(value = "/surplus-plan", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<RestApiResponse> surplusPlan(@RequestParam String username) {
        return ok(dashboardService.surplusPlan(username));
    }

    @GetMapping(value = "/projection", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<RestApiResponse> projection(@RequestParam String username,
                                                      @RequestParam(defaultValue = "10") int years) {
        return ok(dashboardService.projection(username, years));
    }

    private static ResponseEntity<RestApiResponse> ok(Object data) {
        return ResponseEntityBuilder.getBuilder(HttpStatus.OK).successResponse(ApplicationConstants.REQUEST_SUCCESS_DESCRIPTION, data);
    }
}
