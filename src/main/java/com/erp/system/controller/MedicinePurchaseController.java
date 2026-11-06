package com.erp.system.controller;

import com.erp.system.common.util.CommonUtils;
import com.erp.system.constants.MessageKeyConstants;
import com.erp.system.payload.request.CreateMedicinePurchaseRequest;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import com.erp.system.service.medicine.MedicinePurchaseService;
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
@RequestMapping("/api/v1/medicine-purchases")
@RequiredArgsConstructor
public class MedicinePurchaseController {

    private final MedicinePurchaseService purchaseService;
    private final MessageSource messageSource;

    @PostMapping
    public Mono<ResponseEntity<ApiResponse>> createPurchase(
            @RequestHeader(value = "userId", required = false) UUID headerUserId,
            @Valid @RequestBody CreateMedicinePurchaseRequest request) {
        if (request.getUserId() == null && headerUserId != null) {
            request.setUserId(headerUserId);
        }
        return purchaseService.createPurchase(request)
                .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.CREATED, response)))
                .map(response -> ResponseEntity.status(HttpStatus.CREATED).body(response));
    }

    @GetMapping("/{id}")
    public Mono<ResponseEntity<ApiGetResponse>> getPurchaseById(@PathVariable UUID id) {
        return purchaseService.getPurchaseById(id)
                .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.OK, response)))
                .map(response -> ResponseEntity.status(HttpStatus.OK).body(response));
    }

    @GetMapping
    public Mono<ResponseEntity<ApiGetResponse>> getAllPurchases(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return purchaseService.getAllPurchases(search, startDate, endDate, page, size)
                .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.OK, response)))
                .map(response -> ResponseEntity.status(HttpStatus.OK).body(response));
    }
}

