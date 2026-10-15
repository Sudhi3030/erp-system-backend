package com.erp.system.controller;

import com.erp.system.common.util.CommonUtils;
import com.erp.system.constants.MessageKeyConstants;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import com.erp.system.service.therapy.TherapySessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/therapy-sessions")
@RequiredArgsConstructor
public class TherapySessionController {

    private final TherapySessionService therapySessionService;
    private final MessageSource messageSource;

    @GetMapping("/all")
    public Mono<ResponseEntity<ApiGetResponse>> getAllSessions(
            @RequestParam(required = false) UUID patientId,
            @RequestParam(required = false) UUID assignmentId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) UUID userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return therapySessionService.getAllSessions(patientId, assignmentId, status, userId, page, size)
                .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.OK, response)))
                .map(response -> ResponseEntity.status(HttpStatus.OK).body(response));
    }

    @PatchMapping("/{id}/status")
    public Mono<ResponseEntity<ApiResponse>> updateSessionStatus(
            @PathVariable UUID id,
            @RequestParam String status,
            @RequestParam(required = false) String remarks,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return therapySessionService.updateSessionStatus(id, status, remarks, date)
                .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.OK, response)))
                .map(response -> ResponseEntity.status(HttpStatus.OK).body(response));
    }
}
