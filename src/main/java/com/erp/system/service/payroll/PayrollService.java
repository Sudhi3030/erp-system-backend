package com.erp.system.service.payroll;

import com.erp.system.payload.request.CreatePayrollRequest;
import com.erp.system.payload.request.UpdatePayrollStatusRequest;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface PayrollService {

    Mono<ApiGetResponse> getAllPayrolls(String search, String period, String status, int page, int size);

    Mono<ApiGetResponse> getPayrollById(UUID id);

    Mono<ApiGetResponse> getPayrollSummary(String search, String period, String status);

    Mono<ApiResponse> createOrUpdatePayroll(CreatePayrollRequest request);

    Mono<ApiResponse> generatePayrollForPeriod(String period);

    Mono<ApiResponse> recalculatePayroll(UUID id);

    Mono<ApiResponse> updatePayrollStatus(UpdatePayrollStatusRequest request);
}
