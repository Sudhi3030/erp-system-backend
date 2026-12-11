package com.erp.system.controller;

import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.service.revenue.RevenueService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/revenue")
@RequiredArgsConstructor
public class RevenueController {

    private final RevenueService revenueService;

    @GetMapping("/doctor")
    public Mono<ResponseEntity<ApiGetResponse>> getDoctorRevenueReport(
            @RequestParam(required = false) UUID doctorId,
            @RequestParam(defaultValue = "this_month") String period) {
        return revenueService.getDoctorRevenueReport(doctorId, period)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/comparison")
    public Mono<ResponseEntity<ApiGetResponse>> getRevenueComparison(
            @RequestParam(defaultValue = "month") String period) {
        return revenueService.getRevenueComparison(period)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/overall")
    public Mono<ResponseEntity<ApiGetResponse>> getOverallRevenue(
            @RequestParam(defaultValue = "all") String period) {
        return revenueService.getOverallRevenue(period)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/overall/summary")
    public Mono<ResponseEntity<ApiGetResponse>> getOverallRevenueSummary() {
        return revenueService.getOverallRevenueSummary()
                .map(ResponseEntity::ok);
    }
}
