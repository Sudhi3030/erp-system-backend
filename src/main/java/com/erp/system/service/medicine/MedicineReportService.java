package com.erp.system.service.medicine;

import com.erp.system.payload.response.ApiGetResponse;
import reactor.core.publisher.Mono;

import java.time.LocalDate;

public interface MedicineReportService {

    Mono<ApiGetResponse> getRevenueReport(String period, LocalDate fromDate, LocalDate toDate);

    Mono<ApiGetResponse> getProfitReport(String period, LocalDate fromDate, LocalDate toDate);

    Mono<ApiGetResponse> getStockValuation();

    Mono<ApiGetResponse> getTopSellingMedicines(String period, LocalDate fromDate, LocalDate toDate, int limit);

    Mono<ApiGetResponse> getPatientWiseReport(String search, int page, int size);
}

