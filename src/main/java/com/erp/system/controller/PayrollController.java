package com.erp.system.controller;

import com.erp.system.payload.request.CreatePayrollRequest;
import com.erp.system.payload.request.UpdatePayrollStatusRequest;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import com.erp.system.service.payroll.PayrollService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/payroll")
@RequiredArgsConstructor
public class PayrollController {

    private final PayrollService payrollService;

    @GetMapping
    public Mono<ResponseEntity<ApiGetResponse>> getAllPayrolls(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String period,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return payrollService.getAllPayrolls(search, period, status, page, size)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/{id}")
    public Mono<ResponseEntity<ApiGetResponse>> getPayrollById(@PathVariable UUID id) {
        return payrollService.getPayrollById(id)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/summary")
    public Mono<ResponseEntity<ApiGetResponse>> getPayrollSummary(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String period,
            @RequestParam(required = false) String status) {
        return payrollService.getPayrollSummary(search, period, status)
                .map(ResponseEntity::ok);
    }

    @PostMapping
    public Mono<ResponseEntity<ApiResponse>> createOrUpdatePayroll(@RequestBody CreatePayrollRequest request) {
        return payrollService.createOrUpdatePayroll(request)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/generate")
    public Mono<ResponseEntity<ApiResponse>> generatePayrollForPeriod(@RequestParam(defaultValue = "2026-09") String period) {
        return payrollService.generatePayrollForPeriod(period)
                .map(ResponseEntity::ok);
    }

    @PutMapping("/{id}/recalculate")
    public Mono<ResponseEntity<ApiResponse>> recalculatePayroll(@PathVariable UUID id) {
        return payrollService.recalculatePayroll(id)
                .map(ResponseEntity::ok);
    }

    @PutMapping("/status")
    public Mono<ResponseEntity<ApiResponse>> updatePayrollStatus(@RequestBody UpdatePayrollStatusRequest request) {
        return payrollService.updatePayrollStatus(request)
                .map(ResponseEntity::ok);
    }
}
