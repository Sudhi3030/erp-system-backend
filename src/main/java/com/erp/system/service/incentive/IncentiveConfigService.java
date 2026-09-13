package com.erp.system.service.incentive;

import com.erp.system.payload.request.CreateIncentiveConfigRequest;
import com.erp.system.payload.request.UpdateIncentiveConfigRequest;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface IncentiveConfigService {

    Mono<ApiGetResponse> getAllIncentiveConfigs(String search, int page, int size);

    Mono<ApiGetResponse> getIncentiveConfigById(UUID id);

    Mono<ApiGetResponse> getIncentiveConfigsByDoctorId(UUID doctorId);

    Mono<ApiResponse> createIncentiveConfig(CreateIncentiveConfigRequest request);

    Mono<ApiResponse> updateIncentiveConfig(UpdateIncentiveConfigRequest request);

    Mono<ApiResponse> deleteIncentiveConfig(UUID id);
}
