package com.erp.system.service.packageService;

import com.erp.system.payload.request.CreatePackageRequest;
import com.erp.system.payload.request.UpdatePackageRequest;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface PackageService {

    Mono<ApiGetResponse> getAllPackages(String search, int page, int size);

    Mono<ApiGetResponse> getPackageById(UUID id);

    Mono<ApiResponse> createPackage(CreatePackageRequest request);

    Mono<ApiResponse> updatePackage(UpdatePackageRequest request);

    Mono<ApiResponse> deletePackage(UUID id);
}
