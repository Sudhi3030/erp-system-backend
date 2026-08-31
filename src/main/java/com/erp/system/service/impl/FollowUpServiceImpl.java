package com.erp.system.service.impl;

import com.erp.system.exception.ResourceNotFoundException;
import com.erp.system.mapper.FollowUpMapper;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import com.erp.system.persistence.repository.FollowUpRepository;
import com.erp.system.service.FollowUpService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FollowUpServiceImpl implements FollowUpService {

    private final FollowUpRepository followUpRepository;
    private final FollowUpMapper followUpMapper;

    @Override
    public Mono<ApiGetResponse> getAllFollowUps(String search, int page, int size) {
        String searchParam = (search == null || search.trim().isEmpty()) ? null : "%" + search.trim() + "%";
        int limit = size;
        long offset = (long) page * size;

        return followUpRepository.findAllBySearchAndPagination(searchParam, limit, offset)
                .map(followUpMapper::toResponse)
                .collectList()
                .flatMap(followUps -> followUpRepository.countBySearch(searchParam)
                        .map(total -> {
                            ApiGetResponse apiGetResponse = new ApiGetResponse();
                            apiGetResponse.setResult(followUps);
                            apiGetResponse.setTotalElements(total);
                            apiGetResponse.setNoOfElements(followUps.size());
                            int pages = (int) Math.ceil((double) total / size);
                            apiGetResponse.setNoOfPages(pages);
                            return apiGetResponse;
                        })
                );
    }

    @Override
    public Mono<ApiGetResponse> getFollowUpById(UUID id) {
        return followUpRepository.findById(id)
                .filter(f -> !f.getIsDelete())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Follow-up not found")))
                .map(followUpMapper::toResponse)
                .map(response -> {
                    ApiGetResponse apiGetResponse = new ApiGetResponse();
                    apiGetResponse.setResult(response);
                    return apiGetResponse;
                });
    }

    @Transactional
    @Override
    public Mono<ApiResponse> updateFollowUpStatus(UUID id, String status) {
        return followUpRepository.findById(id)
                .filter(f -> !f.getIsDelete())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Follow-up not found")))
                .flatMap(followUp -> {
                    followUp.setStatus(status);
                    followUp.setModifiedAt(LocalDateTime.now());
                    return followUpRepository.save(followUp);
                })
                .thenReturn(new ApiResponse());
    }

    @Transactional
    @Override
    public Mono<ApiResponse> deleteFollowUp(UUID id) {
        return followUpRepository.findById(id)
                .filter(f -> !f.getIsDelete())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Follow-up not found")))
                .flatMap(followUp -> {
                    followUp.setIsDelete(true);
                    followUp.setActive(false);
                    followUp.setModifiedAt(LocalDateTime.now());
                    return followUpRepository.save(followUp);
                })
                .thenReturn(new ApiResponse());
    }
}
