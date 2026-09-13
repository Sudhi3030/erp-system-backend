package com.erp.system.service.socialSubmission.impl;

import com.erp.system.constants.MessageKeyConstants;
import com.erp.system.exception.ResourceNotFoundException;
import com.erp.system.payload.request.CreateSocialSubmissionRequest;
import com.erp.system.payload.request.ReviewSocialSubmissionRequest;
import com.erp.system.payload.request.UpdateSocialSubmissionRequest;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import com.erp.system.persistence.entity.SocialSubmissionEntity;
import com.erp.system.persistence.repository.DoctorRepository;
import com.erp.system.persistence.repository.SocialSubmissionRepository;
import com.erp.system.service.socialSubmission.SocialSubmissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SocialSubmissionServiceImpl implements SocialSubmissionService {

    private final SocialSubmissionRepository socialSubmissionRepository;
    private final DoctorRepository doctorRepository;

    @Override
    public Mono<ApiGetResponse> getAllSubmissions(String search, String status, String contentType, int page, int size) {
        String searchParam = (search == null || search.trim().isEmpty()) ? null : "%" + search.trim() + "%";
        String statusParam = (status == null || status.trim().isEmpty()) ? null : status.trim();
        String typeParam = (contentType == null || contentType.trim().isEmpty()) ? null : contentType.trim();
        int limit = size;
        long offset = (long) page * size;

        return socialSubmissionRepository.findAllBySearchAndPagination(searchParam, statusParam, typeParam, limit, offset)
                .collectList()
                .flatMap(submissions -> socialSubmissionRepository.countBySearch(searchParam, statusParam, typeParam)
                        .map(total -> {
                            ApiGetResponse apiGetResponse = new ApiGetResponse();
                            apiGetResponse.setResult(submissions);
                            apiGetResponse.setTotalElements(total);
                            apiGetResponse.setNoOfElements(submissions.size());
                            int pages = (int) Math.ceil((double) total / size);
                            apiGetResponse.setNoOfPages(pages);
                            return apiGetResponse;
                        })
                );
    }

    @Override
    public Mono<ApiGetResponse> getSubmissionById(UUID id) {
        return socialSubmissionRepository.findJoinedById(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.SOCIAL_SUBMISSION_NOT_FOUND)))
                .map(submission -> {
                    ApiGetResponse apiGetResponse = new ApiGetResponse();
                    apiGetResponse.setResult(submission);
                    return apiGetResponse;
                });
    }

    @Override
    public Mono<ApiGetResponse> getSubmissionsByDoctor(UUID doctorId, String search, String status, int page, int size) {
        return doctorRepository.findById(doctorId)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.DOCTOR_NOT_FOUND)))
                .flatMap(doctor -> {
                    String searchParam = (search == null || search.trim().isEmpty()) ? null : "%" + search.trim() + "%";
                    String statusParam = (status == null || status.trim().isEmpty()) ? null : status.trim();
                    int limit = size;
                    long offset = (long) page * size;

                    return socialSubmissionRepository.findByDoctorIdAndIsDeleteFalse(doctorId, searchParam, statusParam, limit, offset)
                            .collectList()
                            .flatMap(submissions -> socialSubmissionRepository.countByDoctorId(doctorId, searchParam, statusParam)
                                    .map(total -> {
                                        ApiGetResponse apiGetResponse = new ApiGetResponse();
                                        apiGetResponse.setResult(submissions);
                                        apiGetResponse.setTotalElements(total);
                                        apiGetResponse.setNoOfElements(submissions.size());
                                        int pages = (int) Math.ceil((double) total / size);
                                        apiGetResponse.setNoOfPages(pages);
                                        return apiGetResponse;
                                    })
                            );
                });
    }

    @Override
    public Mono<ApiResponse> createSubmission(CreateSocialSubmissionRequest request) {
        return doctorRepository.findById(request.getDoctorId())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.DOCTOR_NOT_FOUND)))
                .flatMap(doctor -> {
                    SocialSubmissionEntity entity = new SocialSubmissionEntity();
                    entity.setUuid(UUID.randomUUID());
                    entity.setDoctorId(request.getDoctorId());
                    entity.setContentType(request.getContentType());
                    entity.setTitle(request.getTitle());
                    entity.setDescription(request.getDescription());
                    entity.setContentCaption(request.getContentCaption());
                    entity.setUrlLink(request.getUrlLink());
                    entity.setLinkDescription(request.getLinkDescription());
                    entity.setStatus("Pending");
                    entity.setSubmissionDate(LocalDate.now());
                    entity.setActive(true);
                    entity.setIsDelete(false);
                    entity.setCreatedAt(LocalDateTime.now());
                    entity.setModifiedAt(LocalDateTime.now());
                    return socialSubmissionRepository.save(entity);
                })
                .thenReturn(new ApiResponse());
    }

    @Override
    public Mono<ApiResponse> updateSubmission(UpdateSocialSubmissionRequest request) {
        return socialSubmissionRepository.findById(request.getUuid())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.SOCIAL_SUBMISSION_NOT_FOUND)))
                .flatMap(existingEntity -> {
                    if (request.getContentType() != null) {
                        existingEntity.setContentType(request.getContentType());
                    }
                    if (request.getTitle() != null) {
                        existingEntity.setTitle(request.getTitle());
                    }
                    if (request.getDescription() != null) {
                        existingEntity.setDescription(request.getDescription());
                    }
                    if (request.getContentCaption() != null) {
                        existingEntity.setContentCaption(request.getContentCaption());
                    }
                    if (request.getUrlLink() != null) {
                        existingEntity.setUrlLink(request.getUrlLink());
                    }
                    if (request.getLinkDescription() != null) {
                        existingEntity.setLinkDescription(request.getLinkDescription());
                    }
                    if (request.getActive() != null) {
                        existingEntity.setActive(request.getActive());
                    }
                    existingEntity.setModifiedAt(LocalDateTime.now());
                    return socialSubmissionRepository.save(existingEntity);
                })
                .thenReturn(new ApiResponse());
    }

    @Override
    public Mono<ApiResponse> resubmitSubmission(UUID id, UpdateSocialSubmissionRequest request) {
        return socialSubmissionRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.SOCIAL_SUBMISSION_NOT_FOUND)))
                .flatMap(existingEntity -> {
                    if (request.getContentType() != null) {
                        existingEntity.setContentType(request.getContentType());
                    }
                    if (request.getTitle() != null) {
                        existingEntity.setTitle(request.getTitle());
                    }
                    if (request.getDescription() != null) {
                        existingEntity.setDescription(request.getDescription());
                    }
                    if (request.getContentCaption() != null) {
                        existingEntity.setContentCaption(request.getContentCaption());
                    }
                    if (request.getUrlLink() != null) {
                        existingEntity.setUrlLink(request.getUrlLink());
                    }
                    if (request.getLinkDescription() != null) {
                        existingEntity.setLinkDescription(request.getLinkDescription());
                    }
                    existingEntity.setStatus("Pending");
                    existingEntity.setSubmissionDate(LocalDate.now());
                    existingEntity.setRejectionReason(null);
                    existingEntity.setModifiedAt(LocalDateTime.now());
                    return socialSubmissionRepository.save(existingEntity);
                })
                .thenReturn(new ApiResponse());
    }

    @Override
    public Mono<ApiResponse> reviewSubmission(UUID id, ReviewSocialSubmissionRequest request) {
        return socialSubmissionRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.SOCIAL_SUBMISSION_NOT_FOUND)))
                .flatMap(existingEntity -> {
                    existingEntity.setStatus(request.getStatus());
                    existingEntity.setRejectionReason(request.getRejectionReason());
                    existingEntity.setReviewedBy(request.getReviewedBy());
                    existingEntity.setReviewedAt(LocalDateTime.now());
                    existingEntity.setModifiedAt(LocalDateTime.now());
                    return socialSubmissionRepository.save(existingEntity);
                })
                .thenReturn(new ApiResponse());
    }

    @Override
    public Mono<ApiResponse> deleteSubmission(UUID id) {
        return socialSubmissionRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.SOCIAL_SUBMISSION_NOT_FOUND)))
                .flatMap(existingEntity -> {
                    existingEntity.setIsDelete(true);
                    existingEntity.setActive(false);
                    existingEntity.setModifiedAt(LocalDateTime.now());
                    return socialSubmissionRepository.save(existingEntity);
                })
                .thenReturn(new ApiResponse());
    }
}
