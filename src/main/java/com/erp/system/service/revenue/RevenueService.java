package com.erp.system.service.revenue;

import com.erp.system.payload.response.ApiGetResponse;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface RevenueService {

    Mono<ApiGetResponse> getDoctorRevenueReport(UUID doctorId, String period);

    Mono<ApiGetResponse> getRevenueComparison(String period);

    Mono<ApiGetResponse> getOverallRevenue(String period);

    Mono<ApiGetResponse> getOverallRevenueSummary();
}
