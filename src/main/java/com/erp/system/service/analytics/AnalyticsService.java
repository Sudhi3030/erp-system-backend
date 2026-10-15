package com.erp.system.service.analytics;

import com.erp.system.payload.response.ApiGetResponse;
import reactor.core.publisher.Mono;

public interface AnalyticsService {

    Mono<ApiGetResponse> getMonthlyAnalytics();
}
