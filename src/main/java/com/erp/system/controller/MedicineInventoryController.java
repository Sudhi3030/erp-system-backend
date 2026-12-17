package com.erp.system.controller;

import com.erp.system.common.util.CommonUtils;
import com.erp.system.constants.MessageKeyConstants;
import com.erp.system.payload.request.StockAdjustmentRequest;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import com.erp.system.service.medicine.MedicineInventoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class MedicineInventoryController {

    private final MedicineInventoryService inventoryService;
    private final MessageSource messageSource;

    @GetMapping("/api/v1/medicines/stock")
    public Mono<ResponseEntity<ApiGetResponse>> getStockSummaries(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return inventoryService.getStockSummaries(search, status, page, size)
                .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.OK, response)))
                .map(response -> ResponseEntity.status(HttpStatus.OK).body(response));
    }

    @GetMapping("/api/v1/medicines/stock/low")
    public Mono<ResponseEntity<ApiGetResponse>> getLowStockMedicines(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return inventoryService.getLowStockMedicines(search, page, size)
                .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.OK, response)))
                .map(response -> ResponseEntity.status(HttpStatus.OK).body(response));
    }

    @GetMapping("/api/v1/medicines/stock/out-of-stock")
    public Mono<ResponseEntity<ApiGetResponse>> getOutOfStockMedicines(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return inventoryService.getOutOfStockMedicines(search, page, size)
                .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.OK, response)))
                .map(response -> ResponseEntity.status(HttpStatus.OK).body(response));
    }

    @GetMapping("/api/v1/medicines/stock/expiry")
    public Mono<ResponseEntity<ApiGetResponse>> getExpiringBatches(
            @RequestParam(required = false, defaultValue = "90") Integer days,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return inventoryService.getExpiringBatches(days, page, size)
                .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.OK, response)))
                .map(response -> ResponseEntity.status(HttpStatus.OK).body(response));
    }

    @GetMapping("/api/v1/medicines/{id}/batches")
    public Mono<ResponseEntity<ApiGetResponse>> getBatchesByMedicine(@PathVariable UUID id) {
        return inventoryService.getBatchesByMedicine(id)
                .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.OK, response)))
                .map(response -> ResponseEntity.status(HttpStatus.OK).body(response));
    }

    @GetMapping("/api/v1/medicine-stock-movements")
    public Mono<ResponseEntity<ApiGetResponse>> getStockMovements(
            @RequestParam(required = false) UUID medicineId,
            @RequestParam(required = false) String movementType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return inventoryService.getStockMovements(medicineId, movementType, page, size)
                .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.OK, response)))
                .map(response -> ResponseEntity.status(HttpStatus.OK).body(response));
    }

    @PostMapping("/api/v1/medicines/stock/adjust")
    public Mono<ResponseEntity<ApiResponse>> adjustStock(
            @RequestHeader(value = "userId", required = false) UUID headerUserId,
            @Valid @RequestBody StockAdjustmentRequest request) {
        if (request.getUserId() == null && headerUserId != null) {
            request.setUserId(headerUserId);
        }
        return inventoryService.adjustStock(request)
                .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.OK, response)))
                .map(response -> ResponseEntity.status(HttpStatus.OK).body(response));
    }
}

