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
import com.erp.system.persistence.repository.PatientRepository;
import com.erp.system.service.PatientService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PatientServiceImpl implements PatientService {

    private final PatientRepository patientRepository;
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
                    return patientRepository.save(patient);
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
