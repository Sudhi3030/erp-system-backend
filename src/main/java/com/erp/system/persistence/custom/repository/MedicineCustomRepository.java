package com.erp.system.persistence.custom.repository;

import com.erp.system.payload.response.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDate;

public interface MedicineCustomRepository {

    Flux<MedicineStockSummaryResponse> getStockSummaries(String search, String status, int limit, long offset);

    Mono<Long> countStockSummaries(String search, String status);

    Flux<MedicineExpiryAlertResponse> getExpiryAlerts(Integer daysThreshold, int limit, long offset);

    Mono<MedicineStockValuationResponse> getStockValuation();

    Mono<MedicineRevenueReportResponse> getRevenueReport(LocalDate fromDate, LocalDate toDate, String period);

    Flux<TopSellingMedicineResponse> getTopSellingMedicines(LocalDate fromDate, LocalDate toDate, int limit);

    Flux<PatientMedicineSummaryResponse> getPatientMedicineSummaries(String search, int limit, long offset);

    Mono<Long> countPatientMedicineSummaries(String search);
}