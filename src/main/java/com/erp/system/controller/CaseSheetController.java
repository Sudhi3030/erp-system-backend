package com.erp.system.controller;

import com.erp.system.common.util.CommonUtils;
import com.erp.system.constants.MessageKeyConstants;
import com.erp.system.payload.request.CreateCaseSheetRequest;
import com.erp.system.payload.request.UpdateCaseSheetRequest;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import com.erp.system.service.casesheet.CaseSheetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/case-sheets")
@RequiredArgsConstructor
public class CaseSheetController {

    private final CaseSheetService caseSheetService;
    private final MessageSource messageSource;

    @GetMapping("/patient/{patientId}")
    public Mono<ResponseEntity<ApiGetResponse>> getCaseSheetsByPatient(@PathVariable String patientId) {
        return caseSheetService.getCaseSheetsByPatient(patientId)
                .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.OK, response)))
                .map(response -> ResponseEntity.status(HttpStatus.OK).body(response));
    }

    @GetMapping("/{id}")
    public Mono<ResponseEntity<ApiGetResponse>> getCaseSheetById(@PathVariable UUID id) {
        return caseSheetService.getCaseSheetById(id)
                .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.OK, response)))
                .map(response -> ResponseEntity.status(HttpStatus.OK).body(response));
    }

    @PostMapping("/create")
    public Mono<ResponseEntity<ApiResponse>> createCaseSheet(
            @RequestHeader(value = "userId", required = false) UUID headerUserId,
            @Valid @RequestBody CreateCaseSheetRequest request) {
        if (request.getUserId() == null && headerUserId != null) {
            request.setUserId(headerUserId);
        }
        return caseSheetService.createCaseSheet(request)
                .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.OK, response)))
                .map(response -> ResponseEntity.status(HttpStatus.OK).body(response));
    }

    @PutMapping("/update")
    public Mono<ResponseEntity<ApiResponse>> updateCaseSheet(
            @RequestHeader(value = "userId", required = false) UUID headerUserId,
            @Valid @RequestBody UpdateCaseSheetRequest request) {
        if (request.getUserId() == null && headerUserId != null) {
            request.setUserId(headerUserId);
        }
        return caseSheetService.updateCaseSheet(request)
                .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.OK, response)))
                .map(response -> ResponseEntity.status(HttpStatus.OK).body(response));
    }

    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<ApiResponse>> deleteCaseSheet(@PathVariable UUID id) {
        return caseSheetService.deleteCaseSheet(id)
                .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.OK, response)))
                .map(response -> ResponseEntity.status(HttpStatus.OK).body(response));
    }
}
