package com.erp.system.service.followup.impl;

import com.erp.system.exception.ResourceNotFoundException;
import com.erp.system.mapper.FollowUpMapper;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import com.erp.system.payload.response.FollowUpResponse;
import com.erp.system.persistence.entity.FollowUpEntity;
import com.erp.system.persistence.repository.ConsultationRepository;
import com.erp.system.persistence.repository.DoctorRepository;
import com.erp.system.persistence.repository.FollowUpRepository;
import com.erp.system.persistence.repository.PatientRepository;
import com.erp.system.persistence.repository.UserRepository;
import com.erp.system.service.followup.FollowUpService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class FollowUpServiceImpl implements FollowUpService {

    private final FollowUpRepository followUpRepository;
    private final FollowUpMapper followUpMapper;
    private final com.erp.system.persistence.custom.repository.FollowUpCustomRepository followUpCustomRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;
    private final ConsultationRepository consultationRepository;

    public FollowUpServiceImpl(FollowUpRepository followUpRepository,
                               FollowUpMapper followUpMapper,
                               com.erp.system.persistence.custom.repository.FollowUpCustomRepository followUpCustomRepository,
                               PatientRepository patientRepository,
                               DoctorRepository doctorRepository,
                               UserRepository userRepository,
                               ConsultationRepository consultationRepository) {
        this.followUpRepository = followUpRepository;
        this.followUpMapper = followUpMapper;
        this.followUpCustomRepository = followUpCustomRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
        this.userRepository = userRepository;
        this.consultationRepository = consultationRepository;
    }

    @Override
    public Mono<ApiGetResponse> getAllFollowUps(String search, int page, int size) {
        return followUpCustomRepository.getFollowUpList(search, page, size)
                .flatMap(followUpResponses -> {
                    List<FollowUpResponse> content = followUpResponses.getContent();
                    return Flux.fromIterable(content)
                            .concatMap(this::enrichDoctorIfMissing)
                            .collectList()
                            .map(enrichedList -> {
                                ApiGetResponse apiGetResponse = new ApiGetResponse();
                                apiGetResponse.setResult(enrichedList);
                                apiGetResponse.setTotalElements(followUpResponses.getTotalElements());
                                apiGetResponse.setNoOfElements(followUpResponses.getNumberOfElements());
                                apiGetResponse.setNoOfPages(followUpResponses.getTotalPages());
                                return apiGetResponse;
                            });
                });
    }

    @Override
    public Mono<ApiGetResponse> getFollowUpById(UUID id) {
        return followUpRepository.findById(id)
                .filter(f -> !f.getIsDelete())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Follow-up not found")))
                .map(followUpMapper::toResponse)
                .flatMap(this::enrichDoctorIfMissing)
                .map(response -> {
                    ApiGetResponse apiGetResponse = new ApiGetResponse();
                    apiGetResponse.setResult(response);
                    return apiGetResponse;
                });
    }

    @Transactional
    @Override
    public Mono<ApiGetResponse> updateFollowUpStatus(UUID id, String status) {
        return updateFollowUpStatus(id, status, null);
    }

    @Transactional
    @Override
    public Mono<ApiGetResponse> updateFollowUpStatus(UUID id, String status, String description) {
        return followUpRepository.findById(id)
                .filter(f -> !f.getIsDelete())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Follow-up not found")))
                .flatMap(followUp -> {
                    if (status != null && !status.trim().isEmpty()) {
                        followUp.setStatus(status.trim());
                    }
                    if (description != null) {
                        followUp.setDescription(description.trim());
                    }
                    followUp.setModifiedAt(LocalDateTime.now());
                    return followUpRepository.save(followUp);
                })
                .map(followUpMapper::toResponse)
                .flatMap(this::enrichDoctorIfMissing)
                .map(response -> {
                    ApiGetResponse apiGetResponse = new ApiGetResponse();
                    apiGetResponse.setResult(response);
                    return apiGetResponse;
                });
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

    private Mono<FollowUpResponse> enrichDoctorIfMissing(FollowUpResponse resp) {
        if (resp.getDoctorName() != null && !resp.getDoctorName().trim().isEmpty() && !resp.getDoctorName().equalsIgnoreCase("Unassigned")) {
            return Mono.just(resp);
        }

        Mono<DoctorInfo> doctorMono = Mono.empty();
        if (resp.getDoctorId() != null) {
            doctorMono = resolveDoctor(resp.getDoctorId());
        } else if (resp.getPatientId() != null && patientRepository != null) {
            Mono<com.erp.system.persistence.entity.PatientEntity> patientMono = patientRepository.findById(resp.getPatientId());
            if (patientMono != null) {
                doctorMono = patientMono.flatMap(patient -> {
                    if (patient.getAssignedDoctor() != null) {
                        return resolveDoctor(patient.getAssignedDoctor());
                    }
                    if (consultationRepository != null) {
                        Flux<com.erp.system.persistence.entity.ConsultationEntity> cFlux = consultationRepository.findAllBySearchAndPagination(patient.getUuid(), null, null, 1, 0);
                        if (cFlux != null) {
                            return cFlux.next()
                                    .flatMap(c -> c.getDoctorId() != null ? resolveDoctor(c.getDoctorId()) : Mono.empty());
                        }
                    }
                    return Mono.empty();
                });
            }
        }

        return doctorMono
                .flatMap(docInfo -> {
                    if (docInfo.getName() != null) {
                        resp.setDoctorId(docInfo.getId());
                        resp.setDoctorName(docInfo.getName());

                        if (resp.getUuid() != null && followUpRepository != null) {
                            Mono<FollowUpEntity> fMono = followUpRepository.findById(resp.getUuid());
                            if (fMono != null) {
                                return fMono.flatMap(entity -> {
                                    entity.setDoctorId(docInfo.getId());
                                    entity.setDoctorName(docInfo.getName());
                                    entity.setModifiedAt(LocalDateTime.now());
                                    return followUpRepository.save(entity);
                                }).thenReturn(resp);
                            }
                        }
                    }
                    return Mono.just(resp);
                })
                .defaultIfEmpty(resp);
    }

    private Mono<DoctorInfo> resolveDoctor(UUID candidateId) {
        if (candidateId == null || doctorRepository == null) {
            return Mono.empty();
        }
        Mono<com.erp.system.persistence.entity.DoctorEntity> docMono = doctorRepository.findById(candidateId);
        if (docMono == null) {
            docMono = doctorRepository.findByUserId(candidateId);
        }
        if (docMono == null) {
            return Mono.empty();
        }
        return docMono
                .flatMap(doc -> {
                    if (doc.getName() != null && !doc.getName().trim().isEmpty()) {
                        return Mono.just(new DoctorInfo(doc.getUuid(), doc.getName()));
                    }
                    if (doc.getUserId() != null && userRepository != null) {
                        Mono<com.erp.system.persistence.entity.UserEntity> userMono = userRepository.findById(doc.getUserId());
                        if (userMono != null) {
                            return userMono.map(u -> new DoctorInfo(doc.getUuid(), u.getName()))
                                    .defaultIfEmpty(new DoctorInfo(doc.getUuid(), "Doctor"));
                        }
                    }
                    return Mono.just(new DoctorInfo(doc.getUuid(), "Doctor"));
                })
                .switchIfEmpty(Mono.<DoctorInfo>defer(() -> {
                    if (userRepository != null) {
                        Mono<com.erp.system.persistence.entity.UserEntity> uMono = userRepository.findById(candidateId);
                        if (uMono != null) {
                            return uMono.map(u -> new DoctorInfo(u.getId(), u.getName()));
                        }
                    }
                    return Mono.empty();
                }));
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

