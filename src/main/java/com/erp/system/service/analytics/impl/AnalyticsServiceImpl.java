package com.erp.system.service.analytics.impl;

import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.MonthlyAnalyticsResponse;
import com.erp.system.persistence.custom.repository.AnalyticsCustomRepository;
import com.erp.system.service.analytics.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class AnalyticsServiceImpl implements AnalyticsService {

    private final AnalyticsCustomRepository analyticsCustomRepository;

    @Override
    public Mono<ApiGetResponse> getMonthlyAnalytics() {
        return Mono.zip(
                analyticsCustomRepository.getRevenueTrend().collectList(),
                analyticsCustomRepository.getLeadSourceBreakdown().collectList(),
                analyticsCustomRepository.getTotalPatientsCount(),
                analyticsCustomRepository.getTotalPaidRevenue(),
                analyticsCustomRepository.getPendingUnpaidBalance()
        ).map(tuple -> {
            MonthlyAnalyticsResponse response = MonthlyAnalyticsResponse.builder()
                    .revenueTrend(tuple.getT1())
                    .leadSources(tuple.getT2())
                    .totalPatients(tuple.getT3())
                    .totalPaidRevenue(tuple.getT4())
                    .pendingUnpaidBalance(tuple.getT5())
                    .build();

            ApiGetResponse apiGetResponse = new ApiGetResponse();
            apiGetResponse.setResult(response);
            return apiGetResponse;
        });
    }
}
