package com.erp.system.service.followup;

import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface FollowUpService {

    Mono<ApiGetResponse> getAllFollowUps(String search, int page, int size);

    Mono<ApiGetResponse> getFollowUpById(UUID id);

    Mono<ApiResponse> updateFollowUpStatus(UUID id, String status);

    Mono<ApiResponse> deleteFollowUp(UUID id);
}
