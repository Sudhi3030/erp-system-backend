package com.erp.system.service.patient;

import com.erp.system.payload.request.BaseRequest;
import com.erp.system.payload.request.CreatePatientRequest;
import com.erp.system.payload.request.UpdatePatientRequest;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface PatientService {

    Mono<ApiGetResponse> getAllPatients(BaseRequest baseRequest);

    Mono<ApiGetResponse> getPatientById(UUID id);

    Mono<ApiGetResponse> getPatientByIdentifier(String identifier);

    Mono<ApiResponse> createPatient(CreatePatientRequest request);

    Mono<ApiResponse> updatePatient(UpdatePatientRequest request);

    Mono<ApiResponse> updateStatus(UUID id, Boolean active);

    Mono<ApiResponse> deletePatient(UUID id);
}
