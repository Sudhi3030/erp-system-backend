package com.erp.system.service.impl;

import com.erp.system.constants.MessageKeyConstants;
import com.erp.system.exception.BadRequestException;
import com.erp.system.exception.ResourceNotFoundException;
import com.erp.system.mapper.ConsultationMapper;
import com.erp.system.payload.request.CreateConsultationRequest;
import com.erp.system.payload.request.UpdateConsultationRequest;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import com.erp.system.payload.response.ConsultationResponse;
import com.erp.system.persistence.entity.ConsultationEntity;
import com.erp.system.persistence.entity.FollowUpEntity;
import com.erp.system.persistence.repository.ConsultationRepository;
import com.erp.system.persistence.repository.FollowUpRepository;
import com.erp.system.persistence.repository.PatientRepository;
import com.erp.system.service.ConsultationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ConsultationServiceImpl implements ConsultationService {

    private final ConsultationRepository consultationRepository;
    private final ConsultationMapper consultationMapper;
    private final PatientRepository patientRepository;
    private final FollowUpRepository followUpRepository;

    @Override
    public Mono<ApiGetResponse> getAllConsultations(UUID patientId, UUID doctorId, String search, int page, int size) {
        String searchParam = (search == null || search.trim().isEmpty()) ? null : "%" + search.trim() + "%";
        int limit = size;
        long offset = (long) page * size;

        return consultationRepository.findAllBySearchAndPagination(patientId, doctorId, searchParam, limit, offset)
                .flatMap(c -> patientRepository.findById(c.getPatientId())
                        .map(patient -> {
                            ConsultationResponse resp = consultationMapper.toResponse(c);
                            resp.setPatientName(patient.getName());
                            return resp;
                        })
                        .defaultIfEmpty(consultationMapper.toResponse(c))
                )
                .collectList()
                .flatMap(consultations -> consultationRepository.countBySearch(patientId, doctorId, searchParam)
                        .map(total -> {
                            ApiGetResponse apiGetResponse = new ApiGetResponse();
                            apiGetResponse.setResult(consultations);
                            apiGetResponse.setTotalElements(total);
                            apiGetResponse.setNoOfElements(consultations.size());
                            int pages = (int) Math.ceil((double) total / size);
                            apiGetResponse.setNoOfPages(pages);
                            return apiGetResponse;
                        })
                );
    }

    @Override
    public Mono<ApiGetResponse> getConsultationById(UUID id) {
        return consultationRepository.findById(id)
                .filter(c -> !c.getIsDelete())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.CONSULTATION_NOT_FOUND)))
                .flatMap(c -> patientRepository.findById(c.getPatientId())
                        .map(patient -> {
                            ConsultationResponse resp = consultationMapper.toResponse(c);
                            resp.setPatientName(patient.getName());
                            return resp;
                        })
                        .defaultIfEmpty(consultationMapper.toResponse(c))
                )
                .map(response -> {
                    ApiGetResponse apiGetResponse = new ApiGetResponse();
                    apiGetResponse.setResult(response);
                    return apiGetResponse;
                });
    }

    @Transactional
    @Override
    public Mono<ApiResponse> createConsultation(CreateConsultationRequest request) {
        return patientRepository.findById(request.getPatientId())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.PATIENT_NOT_FOUND)))
                .flatMap(patient -> {
                    if (Boolean.TRUE.equals(request.getFollowUpNeeded()) && request.getFollowUpDate() == null) {
                        return Mono.error(new BadRequestException(MessageKeyConstants.FOLLOW_UP_DATE_IS_REQUIRED));
                    }

                    ConsultationEntity consultation = consultationMapper.toEntity(request);
                    consultation.setUuid(UUID.randomUUID());
                    if (consultation.getStatus() == null || consultation.getStatus().trim().isEmpty()) {
                        consultation.setStatus("Draft");
                    }
                    consultation.setActive(true);
                    consultation.setIsDelete(false);
                    consultation.setCreatedAt(LocalDateTime.now());
                    consultation.setModifiedAt(LocalDateTime.now());

                    return consultationRepository.save(consultation)
                            .flatMap(savedConsultation -> {
                                if (Boolean.TRUE.equals(request.getFollowUpNeeded())) {
                                    FollowUpEntity followUp = new FollowUpEntity();
                                    followUp.setUuid(UUID.randomUUID());
                                    followUp.setDueDate(request.getFollowUpDate());
                                    followUp.setPatientId(patient.getUuid());
                                    followUp.setPatientName(patient.getName());
                                    followUp.setType(request.getFollowUpType() != null && !request.getFollowUpType().trim().isEmpty() 
                                            ? request.getFollowUpType() : "Treatment Follow-up");
                                    followUp.setPriority(request.getPriority() != null && !request.getPriority().trim().isEmpty() 
                                            ? request.getPriority() : "Normal");
                                    followUp.setStatus("Pending");
                                    followUp.setActive(true);
                                    followUp.setIsDelete(false);
                                    followUp.setCreatedAt(LocalDateTime.now());
                                    followUp.setModifiedAt(LocalDateTime.now());
                                    
                                    return followUpRepository.save(followUp)
                                            .thenReturn(savedConsultation);
                                }
                                return Mono.just(savedConsultation);
                            });
                })
                .thenReturn(new ApiResponse());
    }

    @Transactional
    @Override
    public Mono<ApiResponse> updateConsultation(UpdateConsultationRequest request) {
        return consultationRepository.findById(request.getUuid())
                .filter(c -> !c.getIsDelete())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.CONSULTATION_NOT_FOUND)))
                .flatMap(existingConsultation -> patientRepository.findById(request.getPatientId())
                        .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.PATIENT_NOT_FOUND)))
                        .flatMap(patient -> {
                            if (Boolean.TRUE.equals(request.getFollowUpNeeded()) && request.getFollowUpDate() == null) {
                                return Mono.error(new BadRequestException(MessageKeyConstants.FOLLOW_UP_DATE_IS_REQUIRED));
                            }

                            consultationMapper.updateEntityFromRequest(request, existingConsultation);
                            existingConsultation.setModifiedAt(LocalDateTime.now());

                            return consultationRepository.save(existingConsultation)
                                    .flatMap(savedConsultation -> {
                                        if (Boolean.TRUE.equals(request.getFollowUpNeeded())) {
                                            FollowUpEntity followUp = new FollowUpEntity();
                                            followUp.setUuid(UUID.randomUUID());
                                            followUp.setDueDate(request.getFollowUpDate());
                                            followUp.setPatientId(patient.getUuid());
                                            followUp.setPatientName(patient.getName());
                                            followUp.setType(request.getFollowUpType() != null && !request.getFollowUpType().trim().isEmpty() 
                                                    ? request.getFollowUpType() : "Treatment Follow-up");
                                            followUp.setPriority(request.getPriority() != null && !request.getPriority().trim().isEmpty() 
                                                    ? request.getPriority() : "Normal");
                                            followUp.setStatus("Pending");
                                            followUp.setActive(true);
                                            followUp.setIsDelete(false);
                                            followUp.setCreatedAt(LocalDateTime.now());
                                            followUp.setModifiedAt(LocalDateTime.now());
                                            
                                            return followUpRepository.save(followUp)
                                                    .thenReturn(savedConsultation);
                                        }
                                        return Mono.just(savedConsultation);
                                    });
                        }))
                .thenReturn(new ApiResponse());
    }

    @Transactional
    @Override
    public Mono<ApiResponse> deleteConsultation(UUID id) {
        return consultationRepository.findById(id)
                .filter(c -> !c.getIsDelete())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.CONSULTATION_NOT_FOUND)))
                .flatMap(existingConsultation -> {
                    existingConsultation.setIsDelete(true);
                    existingConsultation.setActive(false);
                    existingConsultation.setModifiedAt(LocalDateTime.now());
                    return consultationRepository.save(existingConsultation);
                })
                .thenReturn(new ApiResponse());
    }
}
