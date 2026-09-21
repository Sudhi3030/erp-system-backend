package com.erp.system.service.doctor;

import com.erp.system.payload.request.CreateDoctorRequest;
import com.erp.system.payload.request.UpdateDoctorRequest;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface DoctorService {

    Mono<ApiGetResponse> getAllDoctors(String search, int page, int size);

    Mono<ApiGetResponse> getAllDoctorsNameDropdown();

    Mono<ApiGetResponse> getDoctorById(UUID id);

    Mono<ApiResponse> createDoctor(CreateDoctorRequest request);

    Mono<ApiResponse> updateDoctor(UpdateDoctorRequest request);

    Mono<ApiResponse> updateStatus(UUID id, Boolean active);

    Mono<ApiResponse> updateAvailability(UUID id, Boolean available);

    Mono<ApiResponse> deleteDoctor(UUID id);
}
