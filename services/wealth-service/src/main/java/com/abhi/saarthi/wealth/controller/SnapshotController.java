package com.abhi.saarthi.wealth.controller;

import com.abhi.saarthi.wealth.constants.ApplicationConstants;
import com.abhi.saarthi.wealth.model.ResponseEntityBuilder;
import com.abhi.saarthi.wealth.model.RestApiResponse;
import com.abhi.saarthi.wealth.service.SnapshotService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/wealth/snapshots")
public class SnapshotController {
    private final SnapshotService snapshotService;

    /** Record today's net worth now (also runs automatically on the 1st of each month). */
    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<RestApiResponse> capture(@RequestParam String username) {
        return ResponseEntityBuilder.getBuilder(HttpStatus.CREATED).successResponse(ApplicationConstants.REQUEST_SUCCESS_DESCRIPTION, snapshotService.capture(username));
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<RestApiResponse> history(@RequestParam String username,
                                                   @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                                                   @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ResponseEntityBuilder.getBuilder(HttpStatus.OK).successResponse(ApplicationConstants.REQUEST_SUCCESS_DESCRIPTION, snapshotService.history(username, from, to));
    }
}
