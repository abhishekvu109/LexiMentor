package com.abhi.saarthi.wealth.controller;

import com.abhi.saarthi.wealth.constants.ApplicationConstants;
import com.abhi.saarthi.wealth.dto.InvestorProfileDTO;
import com.abhi.saarthi.wealth.model.ResponseEntityBuilder;
import com.abhi.saarthi.wealth.model.RestApiResponse;
import com.abhi.saarthi.wealth.service.InvestorProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/wealth/profile")
public class InvestorProfileController {
    private final InvestorProfileService profileService;

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<RestApiResponse> get(@RequestParam String username) {
        return ResponseEntityBuilder.getBuilder(HttpStatus.OK).successResponse(ApplicationConstants.REQUEST_SUCCESS_DESCRIPTION, profileService.get(username));
    }

    @PutMapping(produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<RestApiResponse> upsert(@RequestBody InvestorProfileDTO request) {
        return ResponseEntityBuilder.getBuilder(HttpStatus.OK).successResponse(ApplicationConstants.REQUEST_SUCCESS_DESCRIPTION, profileService.upsert(request));
    }
}
