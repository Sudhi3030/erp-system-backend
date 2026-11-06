package com.erp.system.service.medicine;

import com.erp.system.payload.request.CreateMedicineIssueRequest;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.util.UUID;

public interface MedicineIssueService {

    Mono<ApiResponse> issueMedicine(CreateMedicineIssueRequest request);

    Mono<ApiGetResponse> getIssueById(UUID id);

    Mono<ApiGetResponse> getIssuesByPatient(UUID patientId);

    Mono<ApiGetResponse> getAllIssues(UUID patientId, LocalDate startDate, LocalDate endDate, int page, int size);
}

