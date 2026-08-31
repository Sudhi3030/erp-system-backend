package com.erp.system.service.impl;

import com.erp.system.constants.MessageKeyConstants;
import com.erp.system.exception.BadRequestException;
import com.erp.system.exception.ResourceNotFoundException;
import com.erp.system.mapper.PatientMapper;
import com.erp.system.payload.request.CreatePatientRequest;
import com.erp.system.payload.request.UpdatePatientRequest;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import com.erp.system.payload.response.PatientResponse;
import com.erp.system.persistence.entity.PatientEntity;
import com.erp.system.persistence.entity.FollowUpEntity;
import com.erp.system.persistence.repository.PatientRepository;
import com.erp.system.persistence.repository.FollowUpRepository;
import com.erp.system.service.PatientService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PatientServiceImpl implements PatientService {

    private final PatientRepository patientRepository;
    private final FollowUpRepository followUpRepository;
    private final PatientMapper patientMapper;

    @Override
    public Mono<ApiGetResponse> getAllPatients(String search, int page, int size) {
        String searchParam = (search == null || search.trim().isEmpty()) ? null : "%" + search.trim() + "%";
        int limit = size;
        long offset = (long) page * size;

        return patientRepository.findAllBySearchAndPagination(searchParam, limit, offset)
                .map(patientMapper::toResponse)
                .collectList()
                .flatMap(patients -> patientRepository.countBySearch(searchParam)
                        .map(total -> {
                            ApiGetResponse apiGetResponse = new ApiGetResponse();
                            apiGetResponse.setResult(patients);
                            apiGetResponse.setTotalElements(total);
                            apiGetResponse.setNoOfElements(patients.size());
                            int pages = (int) Math.ceil((double) total / size);
                            apiGetResponse.setNoOfPages(pages);
                            return apiGetResponse;
                        })
                );
    }

    @Override
    public Mono<ApiGetResponse> getPatientById(UUID id) {
        return patientRepository.findById(id)
                .filter(patient -> !patient.getIsDelete())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.PATIENT_NOT_FOUND)))
                .map(patient -> {
                    PatientResponse response = patientMapper.toResponse(patient);
                    ApiGetResponse apiGetResponse = new ApiGetResponse();
                    apiGetResponse.setResult(response);
                    return apiGetResponse;
                });
    }

    @Transactional
    @Override
    public Mono<ApiResponse> createPatient(CreatePatientRequest request) {
        return patientRepository.existsByPhoneNumberAndIsDeleteFalse(request.getPhoneNumber())
                .flatMap(exists -> {
                    if (exists) {
                        return Mono.error(new BadRequestException(MessageKeyConstants.PATIENT_ALREADY_EXISTS));
                    }
                    PatientEntity patient = patientMapper.toEntity(request);
                    patient.setUuid(UUID.randomUUID());
                    patient.setIdNumber("PAT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
                    patient.setRegistrationDate(LocalDate.now());
                    patient.setAge(calculateAge(request.getDateOfBirth()));
                    patient.setActive(true);
                    patient.setIsDelete(false);
                    patient.setCreatedAt(LocalDateTime.now());
                    patient.setModifiedAt(LocalDateTime.now());
                    return patientRepository.save(patient)
                            .flatMap(savedPatient -> {
                                if (savedPatient.getNumberOfSessions() != null && savedPatient.getNumberOfSessions() > 0) {
                                    int interval = savedPatient.getFollowUpInterval() != null && savedPatient.getFollowUpInterval() > 0 
                                            ? savedPatient.getFollowUpInterval() : 1;
                                    java.util.List<FollowUpEntity> followUps = new java.util.ArrayList<>();
                                    for (int i = 1; i <= savedPatient.getNumberOfSessions(); i++) {
                                        FollowUpEntity followUp = new FollowUpEntity();
                                        followUp.setUuid(UUID.randomUUID());
                                        followUp.setDueDate(LocalDate.now().plusDays((long) i * interval));
                                        followUp.setPatientId(savedPatient.getUuid());
                                        followUp.setPatientName(savedPatient.getName());
                                        followUp.setType("Session " + i);
                                        followUp.setPriority("Medium");
                                        followUp.setStatus("Pending");
                                        followUp.setActive(true);
                                        followUp.setIsDelete(false);
                                        followUp.setCreatedAt(LocalDateTime.now());
                                        followUp.setModifiedAt(LocalDateTime.now());
                                        followUps.add(followUp);
                                    }
                                    return followUpRepository.saveAll(followUps).collectList()
                                            .thenReturn(savedPatient);
                                }
                                return Mono.just(savedPatient);
                            });
                })
                .thenReturn(new ApiResponse());
    }

    @Override
    public Mono<ApiResponse> updatePatient(UpdatePatientRequest request) {
        return patientRepository.findById(request.getUuid())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.PATIENT_NOT_FOUND)))
                .flatMap(existingPatient -> {
                    patientMapper.updateEntityFromRequest(request, existingPatient);
                    existingPatient.setAge(calculateAge(request.getDateOfBirth()));
                    existingPatient.setModifiedAt(LocalDateTime.now());
                    return patientRepository.save(existingPatient);
                })
                .thenReturn(new ApiResponse());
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

    private Integer calculateAge(LocalDate dateOfBirth) {
        if (dateOfBirth == null) {
            return null;
        }
        return Period.between(dateOfBirth, LocalDate.now()).getYears();
    }
}
