package com.erp.system.service.followup;

import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface FollowUpService {

    Mono<ApiGetResponse> getAllFollowUps(String search, int page, int size);

    Mono<ApiGetResponse> getFollowUpById(UUID id);

    Mono<ApiGetResponse> updateFollowUpStatus(UUID id, String status);

    Mono<ApiGetResponse> updateFollowUpStatus(UUID id, String status, String description);

    Mono<ApiResponse> deleteFollowUp(UUID id);
}
