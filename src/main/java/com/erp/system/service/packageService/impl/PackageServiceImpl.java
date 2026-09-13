package com.erp.system.service.packageService.impl;

import com.erp.system.constants.MessageKeyConstants;
import com.erp.system.exception.BadRequestException;
import com.erp.system.exception.ResourceNotFoundException;
import com.erp.system.mapper.PackageMapper;
import com.erp.system.payload.request.CreatePackageRequest;
import com.erp.system.payload.request.UpdatePackageRequest;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import com.erp.system.payload.response.PackageResponse;
import com.erp.system.persistence.entity.PackageEntity;
import com.erp.system.persistence.entity.PackageTherapyEntity;
import com.erp.system.persistence.repository.PackageRepository;
import com.erp.system.persistence.repository.PackageTherapyRepository;
import com.erp.system.service.packageService.PackageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PackageServiceImpl implements PackageService {

    private final PackageRepository packageRepository;
    private final PackageTherapyRepository packageTherapyRepository;
    private final PackageMapper packageMapper;

    @Override
    public Mono<ApiGetResponse> getAllPackages(String search, int page, int size) {
        String searchParam = (search == null || search.trim().isEmpty()) ? null : "%" + search.trim() + "%";
        int limit = size;
        long offset = (long) page * size;

        return packageRepository.findAllBySearchAndPagination(searchParam, limit, offset)
                .flatMap(pkg -> {
                    PackageResponse response = packageMapper.toResponse(pkg);
                    return packageTherapyRepository.findIncludedTherapiesByPackageId(pkg.getUuid())
                            .collectList()
                            .map(therapies -> {
                                response.setTherapies(therapies);
                                return response;
                            });
                })
                .collectList()
                .flatMap(packages -> packageRepository.countBySearch(searchParam)
                        .map(total -> {
                            ApiGetResponse apiGetResponse = new ApiGetResponse();
                            apiGetResponse.setResult(packages);
                            apiGetResponse.setTotalElements(total);
                            apiGetResponse.setNoOfElements(packages.size());
                            int pages = (int) Math.ceil((double) total / size);
                            apiGetResponse.setNoOfPages(pages);
                            return apiGetResponse;
                        })
                );
    }

    @Override
    public Mono<ApiGetResponse> getPackageById(UUID id) {
        return packageRepository.findById(id)
                .filter(p -> !p.getIsDelete())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.PACKAGE_NOT_FOUND)))
                .flatMap(pkg -> {
                    PackageResponse response = packageMapper.toResponse(pkg);
                    return packageTherapyRepository.findIncludedTherapiesByPackageId(pkg.getUuid())
                            .collectList()
                            .map(therapies -> {
                                response.setTherapies(therapies);
                                ApiGetResponse apiGetResponse = new ApiGetResponse();
                                apiGetResponse.setResult(response);
                                return apiGetResponse;
                            });
                });
    }

    @Transactional
    @Override
    public Mono<ApiResponse> createPackage(CreatePackageRequest request) {
        return packageRepository.existsByPackageNameIgnoreCaseAndIsDeleteFalse(request.getPackageName())
                .flatMap(exists -> {
                    if (exists) {
                        return Mono.error(new BadRequestException(MessageKeyConstants.PACKAGE_ALREADY_EXISTS));
                    }
                    PackageEntity pkg = packageMapper.toEntity(request);
                    pkg.setUuid(UUID.randomUUID());
                    pkg.setActive(request.getActive());
                    pkg.setIsDelete(false);
                    pkg.setCreatedAt(LocalDateTime.now());
                    pkg.setModifiedAt(LocalDateTime.now());
                    return packageRepository.save(pkg)
                            .flatMap(savedPkg -> {
                                if (request.getTherapies() == null || request.getTherapies().isEmpty()) {
                                    return Mono.just(savedPkg);
                                }
                                List<PackageTherapyEntity> mappings = request.getTherapies().stream()
                                        .map(therapyDto -> {
                                            PackageTherapyEntity mapping = new PackageTherapyEntity();
                                            mapping.setUuid(UUID.randomUUID());
                                            mapping.setPackageId(savedPkg.getUuid());
                                            mapping.setTherapyId(therapyDto.getTherapyId());
                                            mapping.setQuantity(therapyDto.getQuantity());
                                            mapping.setActive(true);
                                            mapping.setIsDelete(false);
                                            mapping.setCreatedAt(LocalDateTime.now());
                                            mapping.setModifiedAt(LocalDateTime.now());
                                            return mapping;
                                        }).toList();
                                return packageTherapyRepository.saveAll(mappings).collectList()
                                        .thenReturn(savedPkg);
                            });
                })
                .thenReturn(new ApiResponse());
    }

    @Transactional
    @Override
    public Mono<ApiResponse> updatePackage(UpdatePackageRequest request) {
        return packageRepository.findById(request.getUuid())
                .filter(p -> !p.getIsDelete())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.PACKAGE_NOT_FOUND)))
                .flatMap(existingPkg -> packageRepository.existsByPackageNameIgnoreCaseAndUuidNotAndIsDeleteFalse(request.getPackageName(), request.getUuid())
                        .flatMap(exists -> {
                            if (exists) {
                                return Mono.error(new BadRequestException(MessageKeyConstants.PACKAGE_ALREADY_EXISTS));
                            }
                            packageMapper.updateEntityFromRequest(request, existingPkg);
                            existingPkg.setModifiedAt(LocalDateTime.now());
                            return packageRepository.save(existingPkg)
                                    .flatMap(savedPkg -> packageTherapyRepository.deleteAllByPackageId(savedPkg.getUuid())
                                            .then(Mono.defer(() -> {
                                                if (request.getTherapies() == null || request.getTherapies().isEmpty()) {
                                                    return Mono.just(savedPkg);
                                                }
                                                List<PackageTherapyEntity> mappings = request.getTherapies().stream()
                                                        .map(therapyDto -> {
                                                            PackageTherapyEntity mapping = new PackageTherapyEntity();
                                                            mapping.setUuid(UUID.randomUUID());
                                                            mapping.setPackageId(savedPkg.getUuid());
                                                            mapping.setTherapyId(therapyDto.getTherapyId());
                                                            mapping.setQuantity(therapyDto.getQuantity());
                                                            mapping.setActive(true);
                                                            mapping.setIsDelete(false);
                                                            mapping.setCreatedAt(LocalDateTime.now());
                                                            mapping.setModifiedAt(LocalDateTime.now());
                                                            return mapping;
                                                        }).toList();
                                                return packageTherapyRepository.saveAll(mappings).collectList()
                                                        .thenReturn(savedPkg);
                                            }))
                                    );
                        })
                )
                .thenReturn(new ApiResponse());
    }

    @Transactional
    @Override
    public Mono<ApiResponse> deletePackage(UUID id) {
        return packageRepository.findById(id)
                .filter(p -> !p.getIsDelete())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.PACKAGE_NOT_FOUND)))
                .flatMap(pkg -> {
                    pkg.setIsDelete(true);
                    pkg.setActive(false);
                    pkg.setModifiedAt(LocalDateTime.now());
                    return packageRepository.save(pkg)
                            .flatMap(savedPkg -> packageTherapyRepository.findAllByPackageIdAndIsDeleteFalse(savedPkg.getUuid())
                                    .flatMap(mapping -> {
                                        mapping.setIsDelete(true);
                                        mapping.setActive(false);
                                        mapping.setModifiedAt(LocalDateTime.now());
                                        return packageTherapyRepository.save(mapping);
                                    })
                                    .then()
                                    .thenReturn(savedPkg)
                            );
                })
                .thenReturn(new ApiResponse());
    }
}
