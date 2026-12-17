package com.erp.system.service.medicine;

import com.erp.system.payload.request.StockAdjustmentRequest;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface MedicineInventoryService {

    Mono<ApiGetResponse> getStockSummaries(String search, String status, int page, int size);

    Mono<ApiGetResponse> getLowStockMedicines(String search, int page, int size);

    Mono<ApiGetResponse> getOutOfStockMedicines(String search, int page, int size);

    Mono<ApiGetResponse> getExpiringBatches(Integer daysThreshold, int page, int size);

    Mono<ApiGetResponse> getBatchesByMedicine(UUID medicineId);

    Mono<ApiGetResponse> getStockMovements(UUID medicineId, String movementType, int page, int size);

    Mono<ApiResponse> adjustStock(StockAdjustmentRequest request);
}

