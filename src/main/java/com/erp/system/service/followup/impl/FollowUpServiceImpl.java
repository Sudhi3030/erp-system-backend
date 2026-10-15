package com.erp.system.service.followup.impl;

import com.erp.system.exception.ResourceNotFoundException;
import com.erp.system.mapper.FollowUpMapper;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import com.erp.system.persistence.repository.FollowUpRepository;
import com.erp.system.service.followup.FollowUpService;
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
    private final com.erp.system.persistence.custom.repository.FollowUpCustomRepository followUpCustomRepository;

    @Override
    public Mono<ApiGetResponse> getAllFollowUps(String search, int page, int size) {
        return followUpCustomRepository.getFollowUpList(search, page, size)
                .map(followUpResponses -> {
                    ApiGetResponse apiGetResponse = new ApiGetResponse();
                    apiGetResponse.setResult(followUpResponses.getContent());
                    apiGetResponse.setTotalElements(followUpResponses.getTotalElements());
                    apiGetResponse.setNoOfElements(followUpResponses.getNumberOfElements());
                    apiGetResponse.setNoOfPages(followUpResponses.getTotalPages());
                    return apiGetResponse;
                });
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
