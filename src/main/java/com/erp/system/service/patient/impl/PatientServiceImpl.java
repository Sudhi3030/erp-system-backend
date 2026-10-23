package com.erp.system.service.patient.impl;

import com.erp.system.constants.MessageKeyConstants;
import com.erp.system.exception.BadRequestException;
import com.erp.system.exception.ResourceNotFoundException;
import com.erp.system.mapper.PatientMapper;
import com.erp.system.payload.request.BaseRequest;
import com.erp.system.payload.request.CreatePatientRequest;
import com.erp.system.payload.request.UpdatePatientRequest;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import com.erp.system.payload.response.PatientResponse;
import com.erp.system.persistence.entity.PatientEntity;
import com.erp.system.persistence.entity.FollowUpEntity;
import com.erp.system.persistence.repository.PatientRepository;
import com.erp.system.persistence.repository.FollowUpRepository;
import com.erp.system.service.patient.PatientService;
import com.erp.system.persistence.custom.repository.PatientCustomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.context.SecurityContext;
import com.erp.system.persistence.entity.UserEntity;
import com.erp.system.persistence.repository.UserRepository;
import com.erp.system.persistence.entity.DoctorEntity;
import com.erp.system.persistence.repository.DoctorRepository;
import com.erp.system.service.notification.NotificationService;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PatientServiceImpl implements PatientService {

    private final PatientRepository patientRepository;
    private final FollowUpRepository followUpRepository;
    private final UserRepository userRepository;
    private final DoctorRepository doctorRepository;
    private final NotificationService notificationService;
    private final PatientMapper patientMapper;
    private final PatientCustomRepository patientCustomRepository;

    @Override
    public Mono<ApiGetResponse> getAllPatients(BaseRequest baseRequest) {
        return ReactiveSecurityContextHolder.getContext()
                .map(SecurityContext::getAuthentication)
                .flatMap(authentication -> {
                    boolean isAdmin = authentication.getAuthorities().stream()
                            .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
                    if (isAdmin) {
                        baseRequest.setUserId(null);
                        return patientCustomRepository.getPatientList(baseRequest, null);
                    } else {
                        return patientCustomRepository.getPatientList(baseRequest, null);
                    }
                })
                .switchIfEmpty(patientCustomRepository.getPatientList(baseRequest, null))
                .flatMap(pageData -> {
                    java.util.List<PatientResponse> patients = new java.util.ArrayList<>(pageData.getContent());
                    return reactor.core.publisher.Flux.fromIterable(patients)
                            .flatMap(patient -> {
                                if (patient.getAge() == null && patient.getDateOfBirth() != null) {
                                    patient.setAge(calculateAge(patient.getDateOfBirth()));
                                }
                                if (patient.getPatientId() == null || patient.getPatientId().trim().isEmpty()) {
                                    patient.setPatientId(patient.getIdNumber());
                                }
                                if (patient.getDoctorName() != null && !patient.getDoctorName().trim().isEmpty() && !patient.getDoctorName().equalsIgnoreCase("Unassigned")) {
                                    patient.setAssignedDoctorName(patient.getDoctorName());
                                    return Mono.just(patient);
                                } else if (patient.getAssignedDoctor() != null) {
                                    return resolveDoctorName(patient.getAssignedDoctor())
                                            .map(name -> {
                                                patient.setDoctorName(name);
                                                patient.setAssignedDoctorName(name);
                                                return patient;
                                            });
                                } else {
                                    patient.setDoctorName("Unassigned");
                                    patient.setAssignedDoctorName("Unassigned");
                                    return Mono.just(patient);
                                }
                            })
                            .collectList()
                            .map(enrichedPatients -> {
                                enrichedPatients.sort((p1, p2) -> {
                                    if (p1.getCreatedAt() != null && p2.getCreatedAt() != null) {
                                        int cmp = p2.getCreatedAt().compareTo(p1.getCreatedAt());
                                        if (cmp != 0) return cmp;
                                    } else if (p1.getCreatedAt() == null && p2.getCreatedAt() != null) {
                                        return 1;
                                    } else if (p1.getCreatedAt() != null && p2.getCreatedAt() == null) {
                                        return -1;
                                    }
                                    if (p2.getIdNumber() != null && p1.getIdNumber() != null) {
                                        return p2.getIdNumber().compareTo(p1.getIdNumber());
                                    }
                                    return 0;
                                });
                                ApiGetResponse apiGetResponse = new ApiGetResponse();
                                apiGetResponse.setResult(enrichedPatients);
                                apiGetResponse.setTotalElements(pageData.getTotalElements());
                                apiGetResponse.setNoOfElements(pageData.getNumberOfElements());
                                apiGetResponse.setNoOfPages(pageData.getTotalPages());
                                return apiGetResponse;
                            });
                });
    }

    @Override
    public Mono<ApiGetResponse> getPatientById(UUID id) {
        return patientRepository.findById(id)
                .filter(patient -> !patient.getIsDelete())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.PATIENT_NOT_FOUND)))
                .flatMap(patient -> {
                    PatientResponse response = patientMapper.toResponse(patient);
                    if (response.getAge() == null && response.getDateOfBirth() != null) {
                        response.setAge(calculateAge(response.getDateOfBirth()));
                    }
                    if (response.getPatientId() == null || response.getPatientId().trim().isEmpty()) {
                        response.setPatientId(response.getIdNumber());
                    }
                    if (response.getAssignedDoctor() != null) {
                        return resolveDoctorName(response.getAssignedDoctor())
                                .map(name -> {
                                    response.setDoctorName(name);
                                    response.setAssignedDoctorName(name);
                                    ApiGetResponse apiGetResponse = new ApiGetResponse();
                                    apiGetResponse.setResult(response);
                                    return apiGetResponse;
                                });
                    } else {
                        response.setDoctorName("Unassigned");
                        response.setAssignedDoctorName("Unassigned");
                        ApiGetResponse apiGetResponse = new ApiGetResponse();
                        apiGetResponse.setResult(response);
                        return Mono.just(apiGetResponse);
                    }
                });
    }

    @Override
    public Mono<ApiGetResponse> getPatientByIdentifier(String identifier) {
        if (identifier == null || identifier.trim().isEmpty()) {
            return Mono.error(new ResourceNotFoundException(MessageKeyConstants.PATIENT_NOT_FOUND));
        }
        return patientRepository.findByPatientIdOrIdNumber(identifier.trim())
                .switchIfEmpty(Mono.defer(() -> {
                    try {
                        UUID uuid = UUID.fromString(identifier.trim());
                        return patientRepository.findById(uuid).filter(p -> !p.getIsDelete());
                    } catch (Exception e) {
                        return Mono.empty();
                    }
                }))
                .filter(patient -> !patient.getIsDelete())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.PATIENT_NOT_FOUND)))
                .flatMap(patient -> {
                    PatientResponse response = patientMapper.toResponse(patient);
                    if (response.getAge() == null && response.getDateOfBirth() != null) {
                        response.setAge(calculateAge(response.getDateOfBirth()));
                    }
                    if (response.getPatientId() == null || response.getPatientId().trim().isEmpty()) {
                        response.setPatientId(response.getIdNumber());
                    }
                    if (response.getAssignedDoctor() != null) {
                        return resolveDoctorName(response.getAssignedDoctor())
                                .map(name -> {
                                    response.setDoctorName(name);
                                    response.setAssignedDoctorName(name);
                                    ApiGetResponse apiGetResponse = new ApiGetResponse();
                                    apiGetResponse.setResult(response);
                                    return apiGetResponse;
                                });
                    } else {
                        response.setDoctorName("Unassigned");
                        response.setAssignedDoctorName("Unassigned");
                        ApiGetResponse apiGetResponse = new ApiGetResponse();
                        apiGetResponse.setResult(response);
                        return Mono.just(apiGetResponse);
                    }
                });
    }

    @Transactional
    @Override
    public Mono<ApiResponse> createPatient(CreatePatientRequest request) {
        return patientRepository.existsByUserIdAndEmailOrPhone(request.getUserId(), request.getEmail(), request.getPhoneNumber())
                .flatMap(exists -> {
                    if (exists) {
                        return Mono.error(new BadRequestException(MessageKeyConstants.PATIENT_ALREADY_EXISTS));
                    }
                    LocalDate today = LocalDate.now();
                    String year2Digit = String.format("%02d", today.getYear() % 100);
                    String month2Digit = String.format("%02d", today.getMonthValue());
                    String prefix = "AIM" + year2Digit + "0" + month2Digit;
                    String prefixPattern = prefix + "%";

                    return patientRepository.findLatestIdNumberByPrefix(prefixPattern)
                            .map(latestId -> {
                                try {
                                    String suffix = latestId.substring(prefix.length());
                                    int serial = Integer.parseInt(suffix) + 1;
                                    return prefix + String.format("%02d", serial);
                                } catch (Exception e) {
                                    return prefix + "01";
                                }
                            })
                            .defaultIfEmpty(prefix + "01")
                            .flatMap(generatedIdNumber -> {
                                PatientEntity patient = patientMapper.toEntity(request);
                                patient.setUserId(request.getUserId());
                                patient.setIdNumber(generatedIdNumber);
                                if (request.getPatientId() != null && !request.getPatientId().trim().isEmpty()) {
                                    patient.setPatientId(request.getPatientId().trim());
                                } else {
                                    patient.setPatientId(generatedIdNumber);
                                }
                                patient.setRegistrationDate(today);
                                Integer calculatedAge = request.getAge();
                                if (calculatedAge == null && request.getDateOfBirth() != null) {
                                    calculatedAge = calculateAge(request.getDateOfBirth());
                                }
                                patient.setAge(calculatedAge);
                                patient.setActive(true);
                                patient.setIsDelete(false);
                                patient.setCreatedAt(LocalDateTime.now());
                                patient.setModifiedAt(LocalDateTime.now());
                                return patientRepository.save(patient)
                                        .flatMap(savedPatient -> {
                                            if (savedPatient.getNumberOfSessions() != null && savedPatient.getNumberOfSessions() > 0) {
                                                int interval = savedPatient.getFollowUpInterval() != null && savedPatient.getFollowUpInterval() > 0 
                                                        ? savedPatient.getFollowUpInterval() : 1;

                                                Mono<String> doctorNameMono = savedPatient.getAssignedDoctor() != null
                                                        ? resolveDoctorName(savedPatient.getAssignedDoctor())
                                                        : Mono.just("Assigned Doctor");

                                                return doctorNameMono.flatMap(doctorName -> {
                                                    LocalDate baseDate = savedPatient.getRegistrationDate() != null 
                                                            ? savedPatient.getRegistrationDate() : LocalDate.now();
                                                    java.util.List<FollowUpEntity> followUps = new java.util.ArrayList<>();
                                                    for (int i = 1; i <= savedPatient.getNumberOfSessions(); i++) {
                                                        FollowUpEntity followUp = new FollowUpEntity();
                                                        followUp.setUserId(request.getUserId());
                                                        followUp.setDueDate(baseDate.plusDays((long) i * interval));
                                                        followUp.setPatientId(savedPatient.getUuid());
                                                        followUp.setPatientName(savedPatient.getName());
                                                        followUp.setDoctorId(savedPatient.getAssignedDoctor());
                                                        followUp.setDoctorName(doctorName);
                                                        followUp.setType("Session " + i);
                                                        followUp.setPriority("Low");
                                                        followUp.setStatus("Pending");
                                                        followUp.setActive(true);
                                                        followUp.setIsDelete(false);
                                                        followUp.setCreatedAt(LocalDateTime.now());
                                                        followUp.setModifiedAt(LocalDateTime.now());
                                                        followUps.add(followUp);
                                                    }
                                                    return followUpRepository.saveAll(followUps).collectList()
                                                            .flatMap(savedList -> notificationService.triggerFollowUpReminders().thenReturn(savedPatient));
                                                });

                                            }
                                            return Mono.just(savedPatient);
                                        });
                            });
                })
                .thenReturn(new ApiResponse());
    }


    @Override
    public Mono<ApiResponse> updatePatient(UpdatePatientRequest request) {
        return patientRepository.existsByUserIdAndEmailOrPhoneExcludingUuid(request.getUserId(), request.getEmail(), request.getPhoneNumber(), request.getUuid())
                .flatMap(exists -> {
                    if (exists) {
                        return Mono.error(new BadRequestException(MessageKeyConstants.PATIENT_ALREADY_EXISTS));
                    }
                    return patientRepository.findById(request.getUuid())
                            .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.PATIENT_NOT_FOUND)))
                            .flatMap(existingPatient -> {
                                patientMapper.updateEntityFromRequest(request, existingPatient);
                                if (request.getPatientId() != null && !request.getPatientId().trim().isEmpty()) {
                                    existingPatient.setPatientId(request.getPatientId().trim());
                                }
                                existingPatient.setUserId(request.getUserId());
                                Integer calculatedAge = request.getAge();
                                if (calculatedAge == null && request.getDateOfBirth() != null) {
                                    calculatedAge = calculateAge(request.getDateOfBirth());
                                }
                                existingPatient.setAge(calculatedAge);
                                existingPatient.setModifiedAt(LocalDateTime.now());
                                return patientRepository.save(existingPatient);
                            })
                            .thenReturn(new ApiResponse());
                });
    }

    @Override
    public Mono<ApiResponse> updateStatus(UUID id, Boolean active) {
        return patientRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.PATIENT_NOT_FOUND)))
                .flatMap(existingPatient -> {
                    existingPatient.setActive(active);
                    existingPatient.setModifiedAt(LocalDateTime.now());
                    return patientRepository.save(existingPatient);
                })
                .thenReturn(new ApiResponse());
    }

    @Override
    public Mono<ApiResponse> deletePatient(UUID id) {
        return patientRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.PATIENT_NOT_FOUND)))
                .flatMap(existingPatient -> {
                    existingPatient.setIsDelete(true);
                    existingPatient.setModifiedAt(LocalDateTime.now());
                    return patientRepository.save(existingPatient);
                })
                .thenReturn(new ApiResponse());
    }

    private Mono<String> resolveDoctorName(UUID candidateId) {
        if (candidateId == null) {
            return Mono.just("Unassigned");
        }
        if (doctorRepository == null) {
            return Mono.just("Doctor");
        }
        Mono<DoctorEntity> byIdMono = doctorRepository.findById(candidateId);
        Mono<DoctorEntity> docById = (byIdMono != null) ? byIdMono : Mono.empty();

        return docById
                .flatMap(doc -> {
                    if (doc.getName() != null && !doc.getName().trim().isEmpty()) {
                        return Mono.just(doc.getName());
                    }
                    if (doc.getUserId() != null && userRepository != null) {
                        Mono<UserEntity> userMono = userRepository.findById(doc.getUserId());
                        if (userMono != null) {
                            return userMono.map(UserEntity::getName).defaultIfEmpty("Doctor");
                        }
                    }
                    return Mono.just("Doctor");
                })
                .switchIfEmpty(Mono.defer(() -> {
                    Mono<DoctorEntity> byUserMono = doctorRepository.findByUserId(candidateId);
                    Mono<DoctorEntity> docByUser = (byUserMono != null) ? byUserMono : Mono.empty();
                    return docByUser.flatMap(doc -> {
                        if (doc.getName() != null && !doc.getName().trim().isEmpty()) {
                            return Mono.just(doc.getName());
                        }
                        if (userRepository != null) {
                            Mono<UserEntity> uMono = userRepository.findById(candidateId);
                            if (uMono != null) {
                                return uMono.map(UserEntity::getName).defaultIfEmpty("Doctor");
                            }
                        }
                        return Mono.just("Doctor");
                    });
                }))
                .switchIfEmpty(Mono.defer(() -> {
                    if (userRepository != null) {
                        Mono<UserEntity> uMono = userRepository.findById(candidateId);
                        if (uMono != null) {
                            return uMono.map(UserEntity::getName);
                        }
                    }
                    return Mono.empty();
                }))
                .defaultIfEmpty("Doctor");
    }

    private Integer calculateAge(LocalDate dateOfBirth) {
        if (dateOfBirth == null) {
            return null;
        }
        return Period.between(dateOfBirth, LocalDate.now()).getYears();
    }
}
