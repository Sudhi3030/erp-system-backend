package com.erp.system.controller;

import com.erp.system.common.util.CommonUtils;
import com.erp.system.constants.MessageKeyConstants;
import com.erp.system.payload.request.CreateMedicineIssueRequest;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import com.erp.system.service.medicine.MedicineIssueService;
import jakarta.validation.Valid;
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
@RequestMapping("/api/v1/medicine-issues")
@RequiredArgsConstructor
public class MedicineIssueController {

    private final MedicineIssueService issueService;
    private final MessageSource messageSource;

    @PostMapping
    public Mono<ResponseEntity<ApiResponse>> issueMedicine(
            @RequestHeader(value = "userId", required = false) UUID headerUserId,
            @Valid @RequestBody CreateMedicineIssueRequest request) {
        if (request.getUserId() == null && headerUserId != null) {
            request.setUserId(headerUserId);
        }
        return issueService.issueMedicine(request)
                .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.CREATED, response)))
                .map(response -> ResponseEntity.status(HttpStatus.CREATED).body(response));
    }

    @GetMapping("/{id}")
    public Mono<ResponseEntity<ApiGetResponse>> getIssueById(@PathVariable UUID id) {
        return issueService.getIssueById(id)
                .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.OK, response)))
                .map(response -> ResponseEntity.status(HttpStatus.OK).body(response));
    }

    @GetMapping("/patient/{patientId}")
    public Mono<ResponseEntity<ApiGetResponse>> getIssuesByPatient(@PathVariable UUID patientId) {
        return issueService.getIssuesByPatient(patientId)
                .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.OK, response)))
                .map(response -> ResponseEntity.status(HttpStatus.OK).body(response));
    }

    @GetMapping
    public Mono<ResponseEntity<ApiGetResponse>> getAllIssues(
            @RequestParam(required = false) UUID patientId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return issueService.getAllIssues(patientId, startDate, endDate, page, size)
                .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.OK, response)))
                .map(response -> ResponseEntity.status(HttpStatus.OK).body(response));
    }
}

