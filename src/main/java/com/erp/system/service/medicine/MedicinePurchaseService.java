package com.erp.system.service.medicine;

import com.erp.system.payload.request.CreateMedicinePurchaseRequest;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.util.UUID;

public interface MedicinePurchaseService {

    Mono<ApiResponse> createPurchase(CreateMedicinePurchaseRequest request);

    Mono<ApiGetResponse> getPurchaseById(UUID id);

    Mono<ApiGetResponse> getAllPurchases(String search, LocalDate startDate, LocalDate endDate, int page, int size);
}

