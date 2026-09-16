package com.erp.system.controller;

import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.service.analytics.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping("/monthly")
    public Mono<ResponseEntity<ApiGetResponse>> getMonthlyAnalytics() {
        return analyticsService.getMonthlyAnalytics()
                .map(ResponseEntity::ok);
    }
}
