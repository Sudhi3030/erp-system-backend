package com.erp.system.persistence.custom.repository;

import com.erp.system.payload.response.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface MedicineCustomRepository {

    Flux<MedicineResponse> getMedicinesWithStock(String search, Boolean active, int limit, long offset);

    Mono<MedicineResponse> getMedicineByIdWithStock(UUID id);

    Flux<MedicineStockSummaryResponse> getStockSummaries(String search, String status, int limit, long offset);

    Mono<Long> countStockSummaries(String search, String status);

    Flux<MedicineExpiryAlertResponse> getExpiryAlerts(Integer daysThreshold, int limit, long offset);

    Mono<MedicineStockValuationResponse> getStockValuation();

    Mono<MedicineRevenueReportResponse> getRevenueReport(LocalDate fromDate, LocalDate toDate, String period);

    Flux<TopSellingMedicineResponse> getTopSellingMedicines(LocalDate fromDate, LocalDate toDate, int limit);

    Flux<PatientMedicineSummaryResponse> getPatientMedicineSummaries(String search, int limit, long offset);

    Mono<Long> countPatientMedicineSummaries(String search);

    Flux<MedicineBatchResponse> getBatchesByMedicineWithDetails(UUID medicineId);

    Flux<MedicineStockMovementResponse> getStockMovementsWithDetails(UUID medicineId, String movementType, int limit, long offset);

    Flux<MedicinePurchaseResponse> getPurchasesWithItems(String search, LocalDate startDate, LocalDate endDate, int limit, long offset);

    Mono<MedicinePurchaseResponse> getPurchaseByIdWithItems(UUID id);

    Flux<MedicineIssueResponse> getIssuesWithItems(UUID patientId, LocalDate startDate, LocalDate endDate, int limit, long offset);

    Mono<MedicineIssueResponse> getIssueByIdWithItems(UUID id);

    Flux<MedicineIssueResponse> getIssuesByPatientWithItems(UUID patientId);
}
