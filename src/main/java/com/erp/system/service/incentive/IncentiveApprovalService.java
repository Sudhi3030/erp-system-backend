package com.erp.system.service.incentive;

import com.erp.system.payload.request.CreateIncentiveApprovalRequest;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface IncentiveApprovalService {

    Mono<ApiGetResponse> getAllIncentiveApprovals(String search, String status, String period, int page, int size);

    Mono<ApiGetResponse> getIncentiveApprovalById(UUID id);

    Mono<ApiGetResponse> getIncentiveApprovalsByDoctorId(UUID doctorId);

    Mono<ApiResponse> createIncentiveApproval(CreateIncentiveApprovalRequest request);

    Mono<ApiResponse> approveIncentive(UUID id, String remarks);

    Mono<ApiResponse> rejectIncentive(UUID id, String remarks);

    Mono<ApiResponse> deleteIncentiveApproval(UUID id);
}
