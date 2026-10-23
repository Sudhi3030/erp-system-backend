package com.erp.system.service.casesheet;

import com.erp.system.payload.request.CreateCaseSheetRequest;
import com.erp.system.payload.request.UpdateCaseSheetRequest;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface CaseSheetService {

    Mono<ApiGetResponse> getCaseSheetsByPatient(String patientIdentifier);

    Mono<ApiGetResponse> getCaseSheetById(UUID id);

    Mono<ApiResponse> createCaseSheet(CreateCaseSheetRequest request);

    Mono<ApiResponse> updateCaseSheet(UpdateCaseSheetRequest request);

    Mono<ApiResponse> deleteCaseSheet(UUID id);
}
