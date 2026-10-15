package com.erp.system.service.therapy;

import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.util.UUID;

public interface TherapySessionService {

    default Mono<ApiGetResponse> getAllSessions(UUID patientId, UUID assignmentId, String status, int page, int size) {
        return getAllSessions(patientId, assignmentId, status, null, page, size);
    }

    Mono<ApiGetResponse> getAllSessions(UUID patientId, UUID assignmentId, String status, UUID userId, int page, int size);

    Mono<ApiResponse> updateSessionStatus(UUID id, String status, String remarks, LocalDate date);
}
