package com.erp.system.service.socialSubmission;

import com.erp.system.payload.request.CreateSocialSubmissionRequest;
import com.erp.system.payload.request.ReviewSocialSubmissionRequest;
import com.erp.system.payload.request.UpdateSocialSubmissionRequest;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface SocialSubmissionService {

    Mono<ApiGetResponse> getAllSubmissions(String search, String status, String contentType, int page, int size);

    Mono<ApiGetResponse> getSubmissionById(UUID id);

    Mono<ApiGetResponse> getSubmissionsByDoctor(UUID doctorId, String search, String status, int page, int size);

    Mono<ApiResponse> createSubmission(CreateSocialSubmissionRequest request);

    Mono<ApiResponse> updateSubmission(UpdateSocialSubmissionRequest request);

    Mono<ApiResponse> resubmitSubmission(UUID id, UpdateSocialSubmissionRequest request);

    Mono<ApiResponse> reviewSubmission(UUID id, ReviewSocialSubmissionRequest request);

    Mono<ApiResponse> deleteSubmission(UUID id);
}
