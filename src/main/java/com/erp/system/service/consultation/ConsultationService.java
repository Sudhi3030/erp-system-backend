package com.erp.system.service.consultation;

import com.erp.system.payload.request.CreateConsultationRequest;
import com.erp.system.payload.request.UpdateConsultationRequest;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface ConsultationService {

    Mono<ApiGetResponse> getAllConsultations(UUID patientId, UUID doctorId, String search, int page, int size);

    Mono<ApiGetResponse> getConsultationById(UUID id);

    Mono<ApiResponse> createConsultation(CreateConsultationRequest request);

    Mono<ApiResponse> updateConsultation(UpdateConsultationRequest request);

    Mono<ApiResponse> deleteConsultation(UUID id);
}
