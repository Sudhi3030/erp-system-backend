package com.erp.system.service.therapy.impl;

import com.erp.system.constants.MessageKeyConstants;
import com.erp.system.exception.ResourceNotFoundException;
import com.erp.system.mapper.TherapyAssignmentMapper;
import com.erp.system.payload.request.CreateTherapyAssignmentRequest;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import com.erp.system.payload.response.TherapyAssignmentResponse;
import com.erp.system.persistence.entity.TherapyAssignmentEntity;
import com.erp.system.persistence.entity.TherapySessionEntity;
import com.erp.system.persistence.repository.*;
import com.erp.system.service.therapy.TherapyAssignmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TherapyAssignmentServiceImpl implements TherapyAssignmentService {

    private final TherapyAssignmentRepository therapyAssignmentRepository;
    private final TherapySessionRepository therapySessionRepository;
    private final TherapyAssignmentMapper therapyAssignmentMapper;
    
    private final PatientRepository patientRepository;
    private final TherapyRepository therapyRepository;
    private final PackageRepository packageRepository;
    private final PackageTherapyRepository packageTherapyRepository;

    @Transactional
    @Override
    public Mono<ApiResponse> assignTherapyOrPackage(CreateTherapyAssignmentRequest request) {
        return patientRepository.findById(request.getPatientId())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.PATIENT_NOT_FOUND)))
                .flatMap(patient -> {
                    LocalDate assignedDate = request.getAssignedDate() != null ? request.getAssignedDate() : LocalDate.now();
                    
                    if ("Standalone".equalsIgnoreCase(request.getAssignmentType())) {
                        if (request.getTherapyId() == null) {
                            return Mono.error(new ResourceNotFoundException(MessageKeyConstants.THERAPY_NOT_FOUND));
                        }
                        return therapyRepository.findById(request.getTherapyId())
                                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.THERAPY_NOT_FOUND)))
                                .flatMap(therapy -> {
                                    TherapyAssignmentEntity assignment = therapyAssignmentMapper.toEntity(request);
                                    assignment.setUuid(UUID.randomUUID());
                                    assignment.setStatus("Active");
                                    assignment.setAssignedDate(assignedDate);
                                    assignment.setActive(true);
                                    assignment.setIsDelete(false);
                                    assignment.setCreatedAt(LocalDateTime.now());
                                    assignment.setModifiedAt(LocalDateTime.now());
                                    
                                    return therapyAssignmentRepository.save(assignment)
                                            .flatMap(savedAssignment -> {
                                                TherapySessionEntity session = new TherapySessionEntity();
                                                session.setUuid(UUID.randomUUID());
                                                session.setPatientId(patient.getUuid());
                                                session.setTherapyAssignmentId(savedAssignment.getUuid());
                                                session.setTherapyId(therapy.getUuid());
                                                session.setSessionNumber(1);
                                                session.setSessionDate(assignedDate);
                                                session.setStatus("Pending");
                                                session.setActive(true);
                                                session.setIsDelete(false);
                                                session.setCreatedAt(LocalDateTime.now());
                                                session.setModifiedAt(LocalDateTime.now());
                                                
                                                return therapySessionRepository.save(session)
                                                        .thenReturn(savedAssignment);
                                            });
                                });
                    } else if ("Package".equalsIgnoreCase(request.getAssignmentType())) {
                        if (request.getPackageId() == null) {
                            return Mono.error(new ResourceNotFoundException(MessageKeyConstants.PACKAGE_NOT_FOUND));
                        }
                        return packageRepository.findById(request.getPackageId())
                                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.PACKAGE_NOT_FOUND)))
                                .flatMap(pkg -> {
                                    TherapyAssignmentEntity assignment = therapyAssignmentMapper.toEntity(request);
                                    assignment.setUuid(UUID.randomUUID());
                                    assignment.setStatus("Active");
                                    assignment.setAssignedDate(assignedDate);
                                    assignment.setActive(true);
                                    assignment.setIsDelete(false);
                                    assignment.setCreatedAt(LocalDateTime.now());
                                    assignment.setModifiedAt(LocalDateTime.now());
                                    
                                    return therapyAssignmentRepository.save(assignment)
                                            .flatMap(savedAssignment -> packageTherapyRepository.findAllByPackageIdAndIsDeleteFalse(pkg.getUuid())
                                                    .collectList()
                                                    .flatMap(mappings -> {
                                                        List<TherapySessionEntity> sessions = new ArrayList<>();
                                                        for (var mapping : mappings) {
                                                            int qty = mapping.getQuantity() != null && mapping.getQuantity() > 0 ? mapping.getQuantity() : 1;
                                                            for (int i = 1; i <= qty; i++) {
                                                                TherapySessionEntity session = new TherapySessionEntity();
                                                                session.setUuid(UUID.randomUUID());
                                                                session.setPatientId(patient.getUuid());
                                                                session.setTherapyAssignmentId(savedAssignment.getUuid());
                                                                session.setTherapyId(mapping.getTherapyId());
                                                                session.setSessionNumber(i);
                                                                session.setSessionDate(assignedDate);
                                                                session.setStatus("Pending");
                                                                session.setActive(true);
                                                                session.setIsDelete(false);
                                                                session.setCreatedAt(LocalDateTime.now());
                                                                session.setModifiedAt(LocalDateTime.now());
                                                                sessions.add(session);
                                                            }
                                                        }
                                                        if (sessions.isEmpty()) {
                                                            return Mono.just(savedAssignment);
                                                        }
                                                        return therapySessionRepository.saveAll(sessions).collectList()
                                                                .thenReturn(savedAssignment);
                                                    }));
                                });
                    } else {
                        return Mono.error(new IllegalArgumentException("Invalid assignment type. Must be 'Standalone' or 'Package'."));
                    }
                })
                .thenReturn(new ApiResponse());
    }

    @Override
    public Mono<ApiGetResponse> getAllAssignments(UUID patientId, String search, int page, int size) {
        String searchParam = (search == null || search.trim().isEmpty()) ? null : "%" + search.trim() + "%";
        int limit = size;
        long offset = (long) page * size;

        return therapyAssignmentRepository.findAllBySearchAndPagination(patientId, searchParam, limit, offset)
                .flatMap(ta -> {
                    Mono<String> patientNameMono = patientRepository.findById(ta.getPatientId()).map(p -> p.getName()).defaultIfEmpty("");
                    Mono<String> therapyNameMono = ta.getTherapyId() != null 
                            ? therapyRepository.findById(ta.getTherapyId()).map(t -> t.getName()).defaultIfEmpty("") 
                            : Mono.just("");
                    Mono<String> packageNameMono = ta.getPackageId() != null 
                            ? packageRepository.findById(ta.getPackageId()).map(p -> p.getPackageName()).defaultIfEmpty("") 
                            : Mono.just("");
                    return Mono.zip(patientNameMono, therapyNameMono, packageNameMono)
                            .map(tuple -> {
                                TherapyAssignmentResponse resp = therapyAssignmentMapper.toResponse(ta);
                                resp.setPatientName(tuple.getT1());
                                resp.setTherapyName(tuple.getT2());
                                resp.setPackageName(tuple.getT3());
                                return resp;
                            });
                })
                .collectList()
                .flatMap(list -> therapyAssignmentRepository.countBySearch(patientId, searchParam)
                        .map(total -> {
                            ApiGetResponse response = new ApiGetResponse();
                            response.setResult(list);
                            response.setTotalElements(total);
                            response.setNoOfElements(list.size());
                            int pages = (int) Math.ceil((double) total / size);
                            response.setNoOfPages(pages);
                            return response;
                        })
                );
    }

    @Override
    public Mono<ApiGetResponse> getAssignmentById(UUID id) {
        return therapyAssignmentRepository.findById(id)
                .filter(ta -> !ta.getIsDelete())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.THERAPY_ASSIGNMENT_NOT_FOUND)))
                .flatMap(ta -> {
                    Mono<String> patientNameMono = patientRepository.findById(ta.getPatientId()).map(p -> p.getName()).defaultIfEmpty("");
                    Mono<String> therapyNameMono = ta.getTherapyId() != null 
                            ? therapyRepository.findById(ta.getTherapyId()).map(t -> t.getName()).defaultIfEmpty("") 
                            : Mono.just("");
                    Mono<String> packageNameMono = ta.getPackageId() != null 
                            ? packageRepository.findById(ta.getPackageId()).map(p -> p.getPackageName()).defaultIfEmpty("") 
                            : Mono.just("");
                    return Mono.zip(patientNameMono, therapyNameMono, packageNameMono)
                            .map(tuple -> {
                                TherapyAssignmentResponse resp = therapyAssignmentMapper.toResponse(ta);
                                resp.setPatientName(tuple.getT1());
                                resp.setTherapyName(tuple.getT2());
                                resp.setPackageName(tuple.getT3());
                                return resp;
                            });
                })
                .map(response -> {
                    ApiGetResponse apiGetResponse = new ApiGetResponse();
                    apiGetResponse.setResult(response);
                    return apiGetResponse;
                });
    }

    @Transactional
    @Override
    public Mono<ApiResponse> deleteAssignment(UUID id) {
        return therapyAssignmentRepository.findById(id)
                .filter(ta -> !ta.getIsDelete())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.THERAPY_ASSIGNMENT_NOT_FOUND)))
                .flatMap(ta -> {
                    ta.setIsDelete(true);
                    ta.setActive(false);
                    ta.setModifiedAt(LocalDateTime.now());
                    
                    return therapyAssignmentRepository.save(ta)
                            .flatMap(savedAssignment -> therapySessionRepository.findAllByTherapyAssignmentIdAndIsDeleteFalse(savedAssignment.getUuid())
                                    .flatMap(session -> {
                                        session.setIsDelete(true);
                                        session.setActive(false);
                                        session.setModifiedAt(LocalDateTime.now());
                                        return therapySessionRepository.save(session);
                                    })
                                    .collectList()
                                    .thenReturn(savedAssignment)
                            );
                })
                .thenReturn(new ApiResponse());
    }
}
