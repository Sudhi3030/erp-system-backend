package com.erp.system.service.medicine;

import com.erp.system.payload.request.CreateMedicineRequest;
import com.erp.system.payload.request.UpdateMedicineRequest;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface MedicineService {

    Mono<ApiResponse> createMedicine(CreateMedicineRequest request);

    Mono<ApiResponse> updateMedicine(UpdateMedicineRequest request);

    Mono<ApiGetResponse> getMedicineById(UUID id);

    Mono<ApiGetResponse> getAllMedicines(String search, Boolean active, int page, int size);

    Mono<ApiGetResponse> getAllActiveMedicines();

    Mono<ApiResponse> deleteMedicine(UUID id);
}

