package com.erp.system.service.impl;

import com.erp.system.constants.MessageKeyConstants;
import com.erp.system.exception.ResourceNotFoundException;
import com.erp.system.payload.enums.IncentiveStatus;
import com.erp.system.payload.request.CreateIncentiveApprovalRequest;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import com.erp.system.persistence.entity.IncentiveApprovalEntity;
import com.erp.system.persistence.repository.DoctorRepository;
import com.erp.system.persistence.repository.IncentiveApprovalRepository;
import com.erp.system.service.IncentiveApprovalService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class IncentiveApprovalServiceImpl implements IncentiveApprovalService {

    private final IncentiveApprovalRepository incentiveApprovalRepository;
    private final DoctorRepository doctorRepository;

    @Override
    public Mono<ApiGetResponse> getAllIncentiveApprovals(String search, String status, String period, int page, int size) {
        String searchParam = (search == null || search.trim().isEmpty()) ? null : "%" + search.trim() + "%";
        String statusParam = (status == null || status.trim().isEmpty()) ? null : status.trim().toUpperCase();
        String periodParam = (period == null || period.trim().isEmpty()) ? null : period.trim();
        int limit = size;
        long offset = (long) page * size;

        return incentiveApprovalRepository.findAllBySearchAndPagination(searchParam, statusParam, periodParam, limit, offset)
                .collectList()
                .flatMap(approvals -> incentiveApprovalRepository.countBySearch(searchParam, statusParam, periodParam)
                        .map(total -> {
                            ApiGetResponse apiGetResponse = new ApiGetResponse();
                            apiGetResponse.setResult(approvals);
                            apiGetResponse.setTotalElements(total);
                            apiGetResponse.setNoOfElements(approvals.size());
                            int pages = (int) Math.ceil((double) total / size);
                            apiGetResponse.setNoOfPages(pages);
                            return apiGetResponse;
                        })
                );
    }

    @Override
    public Mono<ApiGetResponse> getIncentiveApprovalById(UUID id) {
        return incentiveApprovalRepository.findJoinedById(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.INCENTIVE_APPROVAL_NOT_FOUND)))
                .map(approvalResponse -> {
                    ApiGetResponse apiGetResponse = new ApiGetResponse();
                    apiGetResponse.setResult(approvalResponse);
                    return apiGetResponse;
                });
    }

    @Override
    public Mono<ApiGetResponse> getIncentiveApprovalsByDoctorId(UUID doctorId) {
        return doctorRepository.findById(doctorId)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.DOCTOR_NOT_FOUND)))
                .flatMap(doctor -> incentiveApprovalRepository.findByDoctorIdAndIsDeleteFalse(doctorId)
                        .collectList()
                        .map(approvals -> {
                            ApiGetResponse apiGetResponse = new ApiGetResponse();
                            apiGetResponse.setResult(approvals);
                            apiGetResponse.setTotalElements((long) approvals.size());
                            apiGetResponse.setNoOfElements(approvals.size());
                            apiGetResponse.setNoOfPages(1);
                            return apiGetResponse;
                        })
                );
    }

    @Override
    public Mono<ApiResponse> createIncentiveApproval(CreateIncentiveApprovalRequest request) {
        return doctorRepository.findById(request.getDoctorId())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.DOCTOR_NOT_FOUND)))
                .flatMap(doctor -> {
                    IncentiveApprovalEntity entity = new IncentiveApprovalEntity();
                    entity.setUuid(UUID.randomUUID());
                    entity.setDoctorId(request.getDoctorId());
                    entity.setPeriod(request.getPeriod());
                    entity.setTotalRevenue(request.getTotalRevenue());
                    entity.setTargetAmount(request.getTargetAmount());
                    entity.setIncentivePercentage(request.getIncentivePercentage());
                    entity.setCalculatedIncentive(request.getCalculatedIncentive());
                    entity.setStatus(IncentiveStatus.PENDING.name());
                    entity.setRemarks(request.getRemarks());
                    entity.setActive(true);
                    entity.setIsDelete(false);
                    entity.setCreatedAt(LocalDateTime.now());
                    entity.setModifiedAt(LocalDateTime.now());
                    return incentiveApprovalRepository.save(entity);
                })
                .thenReturn(new ApiResponse());
    }

    @Override
    public Mono<ApiResponse> approveIncentive(UUID id, String remarks) {
        return incentiveApprovalRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.INCENTIVE_APPROVAL_NOT_FOUND)))
                .flatMap(existingEntity -> {
                    existingEntity.setStatus(IncentiveStatus.APPROVED.name());
                    existingEntity.setActionDate(LocalDateTime.now());
                    if (remarks != null && !remarks.trim().isEmpty()) {
                        existingEntity.setRemarks(remarks.trim());
                    }
                    existingEntity.setModifiedAt(LocalDateTime.now());
                    return incentiveApprovalRepository.save(existingEntity);
                })
                .thenReturn(new ApiResponse());
    }

    @Override
    public Mono<ApiResponse> rejectIncentive(UUID id, String remarks) {
        return incentiveApprovalRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.INCENTIVE_APPROVAL_NOT_FOUND)))
                .flatMap(existingEntity -> {
                    existingEntity.setStatus(IncentiveStatus.REJECTED.name());
                    existingEntity.setActionDate(LocalDateTime.now());
                    if (remarks != null && !remarks.trim().isEmpty()) {
                        existingEntity.setRemarks(remarks.trim());
                    }
                    existingEntity.setModifiedAt(LocalDateTime.now());
                    return incentiveApprovalRepository.save(existingEntity);
                })
                .thenReturn(new ApiResponse());
    }

    @Override
    public Mono<ApiResponse> deleteIncentiveApproval(UUID id) {
        return incentiveApprovalRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.INCENTIVE_APPROVAL_NOT_FOUND)))
                .flatMap(existingEntity -> {
                    existingEntity.setIsDelete(true);
                    existingEntity.setActive(false);
                    existingEntity.setModifiedAt(LocalDateTime.now());
                    return incentiveApprovalRepository.save(existingEntity);
                })
                .thenReturn(new ApiResponse());
    }
}
