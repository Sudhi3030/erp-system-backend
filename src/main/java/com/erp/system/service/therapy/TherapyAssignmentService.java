package com.erp.system.service.therapy;

import com.erp.system.payload.request.CreateTherapyAssignmentRequest;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface TherapyAssignmentService {

    Mono<ApiResponse> assignTherapyOrPackage(CreateTherapyAssignmentRequest request);

    default Mono<ApiGetResponse> getAllAssignments(UUID patientId, String search, int page, int size) {
        return getAllAssignments(patientId, search, null, page, size);
    }

    Mono<ApiGetResponse> getAllAssignments(UUID patientId, String search, UUID userId, int page, int size);

    Mono<ApiGetResponse> getAssignmentById(UUID id);

    Mono<ApiResponse> deleteAssignment(UUID id);
}
