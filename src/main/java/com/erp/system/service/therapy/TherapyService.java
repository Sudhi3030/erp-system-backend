package com.erp.system.service.therapy;

import com.erp.system.payload.request.CreateTherapyRequest;
import com.erp.system.payload.request.UpdateTherapyRequest;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface TherapyService {

    Mono<ApiGetResponse> getAllTherapies(String search, int page, int size);

    Mono<ApiGetResponse> getAllTherapiesDropdown();

    Mono<ApiGetResponse> getTherapyById(UUID id);

    Mono<ApiResponse> createTherapy(CreateTherapyRequest request);

    Mono<ApiResponse> updateTherapy(UpdateTherapyRequest request);

    Mono<ApiResponse> deleteTherapy(UUID id);
}
