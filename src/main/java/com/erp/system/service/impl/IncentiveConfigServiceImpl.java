package com.erp.system.service.impl;

import com.erp.system.constants.MessageKeyConstants;
import com.erp.system.exception.ResourceNotFoundException;
import com.erp.system.payload.request.CreateIncentiveConfigRequest;
import com.erp.system.payload.request.UpdateIncentiveConfigRequest;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import com.erp.system.persistence.entity.IncentiveConfigEntity;
import com.erp.system.persistence.repository.DoctorRepository;
import com.erp.system.persistence.repository.IncentiveConfigRepository;
import com.erp.system.service.IncentiveConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class IncentiveConfigServiceImpl implements IncentiveConfigService {

    private final IncentiveConfigRepository incentiveConfigRepository;
    private final DoctorRepository doctorRepository;

    @Override
    public Mono<ApiGetResponse> getAllIncentiveConfigs(String search, int page, int size) {
        String searchParam = (search == null || search.trim().isEmpty()) ? null : "%" + search.trim() + "%";
        int limit = size;
        long offset = (long) page * size;

        return incentiveConfigRepository.findAllBySearchAndPagination(searchParam, limit, offset)
                .collectList()
                .flatMap(configs -> incentiveConfigRepository.countBySearch(searchParam)
                        .map(total -> {
                            ApiGetResponse apiGetResponse = new ApiGetResponse();
                            apiGetResponse.setResult(configs);
                            apiGetResponse.setTotalElements(total);
                            apiGetResponse.setNoOfElements(configs.size());
                            int pages = (int) Math.ceil((double) total / size);
                            apiGetResponse.setNoOfPages(pages);
                            return apiGetResponse;
                        })
                );
    }

    @Override
    public Mono<ApiGetResponse> getIncentiveConfigById(UUID id) {
        return incentiveConfigRepository.findJoinedById(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.INCENTIVE_CONFIG_NOT_FOUND)))
                .map(configResponse -> {
                    ApiGetResponse apiGetResponse = new ApiGetResponse();
                    apiGetResponse.setResult(configResponse);
                    return apiGetResponse;
                });
    }

    @Override
    public Mono<ApiGetResponse> getIncentiveConfigsByDoctorId(UUID doctorId) {
        return doctorRepository.findById(doctorId)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.DOCTOR_NOT_FOUND)))
                .flatMap(doctor -> incentiveConfigRepository.findByDoctorIdAndIsDeleteFalse(doctorId)
                        .collectList()
                        .map(configs -> {
                            ApiGetResponse apiGetResponse = new ApiGetResponse();
                            apiGetResponse.setResult(configs);
                            apiGetResponse.setTotalElements((long) configs.size());
                            apiGetResponse.setNoOfElements(configs.size());
                            apiGetResponse.setNoOfPages(1);
                            return apiGetResponse;
                        })
                );
    }

    @Override
    public Mono<ApiResponse> createIncentiveConfig(CreateIncentiveConfigRequest request) {
        return doctorRepository.findById(request.getDoctorId())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.DOCTOR_NOT_FOUND)))
                .flatMap(doctor -> {
                    IncentiveConfigEntity entity = new IncentiveConfigEntity();
                    entity.setUuid(UUID.randomUUID());
                    entity.setDoctorId(request.getDoctorId());
                    entity.setTargetAmount(request.getTargetAmount());
                    entity.setIncentivePercentage(request.getIncentivePercentage());
                    entity.setEffectiveDate(request.getEffectiveDate());
                    entity.setActive(true);
                    entity.setIsDelete(false);
                    entity.setCreatedAt(LocalDateTime.now());
                    entity.setModifiedAt(LocalDateTime.now());
                    return incentiveConfigRepository.save(entity);
                })
                .thenReturn(new ApiResponse());
    }

    @Override
    public Mono<ApiResponse> updateIncentiveConfig(UpdateIncentiveConfigRequest request) {
        return incentiveConfigRepository.findById(request.getUuid())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.INCENTIVE_CONFIG_NOT_FOUND)))
                .flatMap(existingEntity -> doctorRepository.findById(request.getDoctorId())
                        .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.DOCTOR_NOT_FOUND)))
                        .flatMap(doctor -> {
                            existingEntity.setDoctorId(request.getDoctorId());
                            existingEntity.setTargetAmount(request.getTargetAmount());
                            existingEntity.setIncentivePercentage(request.getIncentivePercentage());
                            existingEntity.setEffectiveDate(request.getEffectiveDate());
                            if (request.getActive() != null) {
                                existingEntity.setActive(request.getActive());
                            }
                            existingEntity.setModifiedAt(LocalDateTime.now());
                            return incentiveConfigRepository.save(existingEntity);
                        })
                )
                .thenReturn(new ApiResponse());
    }

    @Override
    public Mono<ApiResponse> deleteIncentiveConfig(UUID id) {
        return incentiveConfigRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.INCENTIVE_CONFIG_NOT_FOUND)))
                .flatMap(existingEntity -> {
                    existingEntity.setIsDelete(true);
                    existingEntity.setActive(false);
                    existingEntity.setModifiedAt(LocalDateTime.now());
                    return incentiveConfigRepository.save(existingEntity);
                })
                .thenReturn(new ApiResponse());
    }
}
