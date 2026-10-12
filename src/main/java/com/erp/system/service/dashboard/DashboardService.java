package com.erp.system.service.dashboard;

import com.erp.system.payload.response.ApiGetResponse;
import reactor.core.publisher.Mono;

public interface DashboardService {
    Mono<ApiGetResponse> getAdminDashboard();
}