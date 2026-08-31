package com.erp.system.service.impl;

import com.erp.system.constants.MessageKeyConstants;
import com.erp.system.exception.BadRequestException;
import com.erp.system.exception.ResourceNotFoundException;
import com.erp.system.mapper.TherapyMapper;
import com.erp.system.payload.request.CreateTherapyRequest;
import com.erp.system.payload.request.UpdateTherapyRequest;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import com.erp.system.payload.response.TherapyResponse;
import com.erp.system.persistence.entity.TherapyEntity;
import com.erp.system.persistence.repository.TherapyRepository;
import com.erp.system.service.TherapyService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TherapyServiceImpl implements TherapyService {

    private final TherapyRepository therapyRepository;
    private final TherapyMapper therapyMapper;

    @Override
    public Mono<ApiGetResponse> getAllTherapies(String search, int page, int size) {
        String searchParam = (search == null || search.trim().isEmpty()) ? null : "%" + search.trim() + "%";
        int limit = size;
        long offset = (long) page * size;

        return therapyRepository.findAllBySearchAndPagination(searchParam, limit, offset)
                .map(therapyMapper::toResponse)
                .collectList()
                .flatMap(therapies -> therapyRepository.countBySearch(searchParam)
                        .map(total -> {
                            ApiGetResponse apiGetResponse = new ApiGetResponse();
                            apiGetResponse.setResult(therapies);
                            apiGetResponse.setTotalElements(total);
                            apiGetResponse.setNoOfElements(therapies.size());
                            int pages = (int) Math.ceil((double) total / size);
                            apiGetResponse.setNoOfPages(pages);
                            return apiGetResponse;
                        })
                );
    }

    @Override
    public Mono<ApiGetResponse> getTherapyById(UUID id) {
        return therapyRepository.findById(id)
                .filter(t -> !t.getIsDelete())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.THERAPY_NOT_FOUND)))
                .map(therapyMapper::toResponse)
                .map(response -> {
                    ApiGetResponse apiGetResponse = new ApiGetResponse();
                    apiGetResponse.setResult(response);
                    return apiGetResponse;
                });
    }

    @Override
    public Mono<ApiResponse> createTherapy(CreateTherapyRequest request) {
        return therapyRepository.existsByNameIgnoreCaseAndIsDeleteFalse(request.getName())
                .flatMap(exists -> {
                    if (exists) {
                        return Mono.error(new BadRequestException(MessageKeyConstants.THERAPY_ALREADY_EXISTS));
                    }
                    TherapyEntity therapy = therapyMapper.toEntity(request);
                    therapy.setUuid(UUID.randomUUID());
                    therapy.setActive(request.getActive());
                    therapy.setIsDelete(false);
                    therapy.setCreatedAt(LocalDateTime.now());
                    therapy.setModifiedAt(LocalDateTime.now());
                    return therapyRepository.save(therapy);
                })
                .thenReturn(new ApiResponse());
    }

    @Override
    public Mono<ApiResponse> updateTherapy(UpdateTherapyRequest request) {
        return therapyRepository.findById(request.getUuid())
                .filter(t -> !t.getIsDelete())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.THERAPY_NOT_FOUND)))
                .flatMap(existingTherapy -> therapyRepository.existsByNameIgnoreCaseAndUuidNotAndIsDeleteFalse(request.getName(), request.getUuid())
                        .flatMap(exists -> {
                            if (exists) {
                                return Mono.error(new BadRequestException(MessageKeyConstants.THERAPY_ALREADY_EXISTS));
                            }
                            therapyMapper.updateEntityFromRequest(request, existingTherapy);
                            existingTherapy.setModifiedAt(LocalDateTime.now());
                            return therapyRepository.save(existingTherapy);
                        })
                )
                .thenReturn(new ApiResponse());
    }

    @Override
    public Mono<ApiResponse> deleteTherapy(UUID id) {
        return therapyRepository.findById(id)
                .filter(t -> !t.getIsDelete())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.THERAPY_NOT_FOUND)))
                .flatMap(therapy -> {
                    therapy.setIsDelete(true);
                    therapy.setActive(false);
                    therapy.setModifiedAt(LocalDateTime.now());
                    return therapyRepository.save(therapy);
                })
                .thenReturn(new ApiResponse());
    }
}
