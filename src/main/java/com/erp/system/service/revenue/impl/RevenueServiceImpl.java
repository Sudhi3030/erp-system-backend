package com.erp.system.service.revenue.impl;

import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.DoctorRevenueResponse;
import com.erp.system.payload.response.OverallRevenueResponse;
import com.erp.system.persistence.custom.repository.RevenueCustomRepository;
import com.erp.system.service.revenue.RevenueService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RevenueServiceImpl implements RevenueService {

    private final RevenueCustomRepository revenueCustomRepository;

    @Override
    public Mono<ApiGetResponse> getDoctorRevenueReport(UUID doctorId, String period) {
        String filterPeriod = (period == null || period.trim().isEmpty()) ? "this_month" : period.trim();
        return revenueCustomRepository.getDoctorRevenueReport(doctorId, filterPeriod)
                .collectList()
                .map(list -> {
                    ApiGetResponse response = new ApiGetResponse();
                    response.setResult(list);
                    response.setTotalElements((long) list.size());
                    response.setNoOfElements(list.size());
                    response.setNoOfPages(1);
                    return response;
                });
    }

    @Override
    public Mono<ApiGetResponse> getRevenueComparison(String period) {
        String filterPeriod = (period == null || period.trim().isEmpty()) ? "month" : period.trim();
        return revenueCustomRepository.getRevenueComparison(filterPeriod)
                .collectList()
                .map(list -> {
                    ApiGetResponse response = new ApiGetResponse();
                    response.setResult(list);
                    response.setTotalElements((long) list.size());
                    response.setNoOfElements(list.size());
                    response.setNoOfPages(1);
                    return response;
                });
    }

    @Override
    public Mono<ApiGetResponse> getOverallRevenue(String period) {
        String filterPeriod = (period == null || period.trim().isEmpty()) ? "all" : period.trim();
        return revenueCustomRepository.getDoctorRevenueReport(null, filterPeriod)
                .collectList()
                .map(list -> {
                    BigDecimal totalRev = list.stream()
                            .map(DoctorRevenueResponse::getTotalRevenue)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);

                    OverallRevenueResponse overall = OverallRevenueResponse.builder()
                            .totalRevenue(totalRev)
                            .pendingPayments(BigDecimal.ZERO)
                            .period(filterPeriod)
                            .build();

                    ApiGetResponse response = new ApiGetResponse();
                    response.setResult(overall);
                    return response;
                });
    }

    @Override
    public Mono<ApiGetResponse> getOverallRevenueSummary() {
        return revenueCustomRepository.getOverallRevenueSummary()
                .map(summary -> {
                    ApiGetResponse response = new ApiGetResponse();
                    response.setResult(summary);
                    return response;
                });
    }
}
