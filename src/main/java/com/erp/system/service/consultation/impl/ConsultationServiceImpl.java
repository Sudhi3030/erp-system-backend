package com.erp.system.service.consultation.impl;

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
import com.erp.system.persistence.entity.DoctorEntity;
import com.erp.system.persistence.entity.FollowUpEntity;
import com.erp.system.persistence.entity.UserEntity;
import com.erp.system.persistence.repository.ConsultationRepository;
import com.erp.system.persistence.repository.DoctorRepository;
import com.erp.system.persistence.repository.FollowUpRepository;
import com.erp.system.persistence.repository.PatientRepository;
import com.erp.system.persistence.repository.UserRepository;
import com.erp.system.service.consultation.ConsultationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class ConsultationServiceImpl implements ConsultationService {

    private final ConsultationRepository consultationRepository;
    private final ConsultationMapper consultationMapper;
    private final PatientRepository patientRepository;
    private final FollowUpRepository followUpRepository;
    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;
    private final com.erp.system.persistence.custom.repository.ConsultationCustomRepository consultationCustomRepository;

    public ConsultationServiceImpl(ConsultationRepository consultationRepository,
                                   ConsultationMapper consultationMapper,
                                   PatientRepository patientRepository,
                                   FollowUpRepository followUpRepository,
                                   DoctorRepository doctorRepository,
                                   UserRepository userRepository,
                                   com.erp.system.persistence.custom.repository.ConsultationCustomRepository consultationCustomRepository) {
        this.consultationRepository = consultationRepository;
        this.consultationMapper = consultationMapper;
        this.patientRepository = patientRepository;
        this.followUpRepository = followUpRepository;
        this.doctorRepository = doctorRepository;
        this.userRepository = userRepository;
        this.consultationCustomRepository = consultationCustomRepository;
    }

    @Override
    public Mono<ApiGetResponse> getAllConsultations(UUID patientId, UUID doctorId, String search, int page, int size) {
        return consultationCustomRepository.getConsultationList(patientId, doctorId, search, page, size)
                .map(consultationResponses -> {
                    ApiGetResponse apiGetResponse = new ApiGetResponse();
                    apiGetResponse.setResult(consultationResponses.getContent());
                    apiGetResponse.setTotalElements(consultationResponses.getTotalElements());
                    apiGetResponse.setNoOfElements(consultationResponses.getNumberOfElements());
                    apiGetResponse.setNoOfPages(consultationResponses.getTotalPages());
                    return apiGetResponse;
                });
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
                    consultation.setUserId(request.getUserId());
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
                                    followUp.setUserId(request.getUserId());
                                    followUp.setDueDate(request.getFollowUpDate());
                                    followUp.setPatientId(patient.getUuid());
                                    followUp.setPatientName(patient.getName());
                                    followUp.setType(request.getFollowUpType() != null && !request.getFollowUpType().trim().isEmpty() 
                                            ? request.getFollowUpType() : "Treatment Follow-up");
                                    followUp.setPriority(request.getPriority() != null && !request.getPriority().trim().isEmpty() 
                                            ? request.getPriority() : "Normal");
                                    followUp.setStatus("Pending");
                                    followUp.setDescription(request.getFollowUpNotes());
                                    followUp.setActive(true);
                                    followUp.setIsDelete(false);
                                    followUp.setCreatedAt(LocalDateTime.now());
                                    followUp.setModifiedAt(LocalDateTime.now());
                                    
                                    return resolveDoctor(request.getDoctorId(), patient.getAssignedDoctor(), request.getUserId())
                                            .flatMap(docInfo -> {
                                                followUp.setDoctorId(docInfo.getId());
                                                followUp.setDoctorName(docInfo.getName());
                                                return followUpRepository.save(followUp);
                                            })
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
                            existingConsultation.setUserId(request.getUserId());
                            existingConsultation.setModifiedAt(LocalDateTime.now());

                            return consultationRepository.save(existingConsultation)
                                    .flatMap(savedConsultation -> {
                                        if (Boolean.TRUE.equals(request.getFollowUpNeeded())) {
                                            FollowUpEntity followUp = new FollowUpEntity();
                                            followUp.setUserId(request.getUserId());
                                            followUp.setDueDate(request.getFollowUpDate());
                                            followUp.setPatientId(patient.getUuid());
                                            followUp.setPatientName(patient.getName());
                                            followUp.setType(request.getFollowUpType() != null && !request.getFollowUpType().trim().isEmpty() 
                                                    ? request.getFollowUpType() : "Treatment Follow-up");
                                            followUp.setPriority(request.getPriority() != null && !request.getPriority().trim().isEmpty() 
                                                    ? request.getPriority() : "Normal");
                                            followUp.setStatus("Pending");
                                            followUp.setDescription(request.getFollowUpNotes());
                                            followUp.setActive(true);
                                            followUp.setIsDelete(false);
                                            followUp.setCreatedAt(LocalDateTime.now());
                                            followUp.setModifiedAt(LocalDateTime.now());
                                            
                                            return resolveDoctor(request.getDoctorId(), patient.getAssignedDoctor(), request.getUserId())
                                                    .flatMap(docInfo -> {
                                                        followUp.setDoctorId(docInfo.getId());
                                                        followUp.setDoctorName(docInfo.getName());
                                                        return followUpRepository.save(followUp);
                                                    })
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

    private Mono<DoctorInfo> resolveDoctor(UUID doctorId, UUID patientAssignedDoctor, UUID userId) {
        UUID candidateId = doctorId != null ? doctorId : (patientAssignedDoctor != null ? patientAssignedDoctor : userId);
        if (candidateId == null) {
            return Mono.just(new DoctorInfo(null, null));
        }
        if (doctorRepository == null) {
            return Mono.just(new DoctorInfo(candidateId, "Doctor"));
        }
        Mono<DoctorEntity> docMono = doctorRepository.findById(candidateId);
        if (docMono == null) {
            docMono = doctorRepository.findByUserId(candidateId);
        }
        if (docMono == null) {
            return Mono.just(new DoctorInfo(candidateId, "Doctor"));
        }
        return docMono
                .flatMap(doc -> {
                    if (doc.getName() != null && !doc.getName().trim().isEmpty()) {
                        return Mono.just(new DoctorInfo(doc.getUuid(), doc.getName()));
                    }
                    if (doc.getUserId() != null && userRepository != null) {
                        Mono<UserEntity> userMono = userRepository.findById(doc.getUserId());
                        if (userMono != null) {
                            return userMono.map(u -> new DoctorInfo(doc.getUuid(), u.getName()))
                                    .defaultIfEmpty(new DoctorInfo(doc.getUuid(), "Doctor"));
                        }
                    }
                    return Mono.just(new DoctorInfo(doc.getUuid(), "Doctor"));
                })
                .switchIfEmpty(Mono.<DoctorInfo>defer(() -> {
                    if (userRepository != null) {
                        Mono<UserEntity> uMono = userRepository.findById(candidateId);
                        if (uMono != null) {
                            return uMono.map(u -> new DoctorInfo(u.getId(), u.getName()));
                        }
                    }
                    return Mono.just(new DoctorInfo(candidateId, "Doctor"));
                }))
                .defaultIfEmpty(new DoctorInfo(candidateId, "Doctor"));
    }

    private static class DoctorInfo {
        private final UUID id;
        private final String name;

        public DoctorInfo(UUID id, String name) {
            this.id = id;
            this.name = name;
        }

        public UUID getId() {
            return id;
        }

        public String getName() {
            return name;
        }
    }
}

