package com.erp.system.service.therapy.impl;

import com.erp.system.constants.MessageKeyConstants;
import com.erp.system.exception.ResourceNotFoundException;
import com.erp.system.mapper.TherapyAssignmentMapper;
import com.erp.system.payload.request.CreateTherapyAssignmentRequest;
import com.erp.system.payload.request.TherapyAssignmentItemRequest;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import com.erp.system.payload.response.TherapyAssignmentResponse;
import com.erp.system.persistence.custom.repository.TherapyAssignmentCustomRepository;
import com.erp.system.persistence.entity.InvoiceEntity;
import com.erp.system.persistence.entity.PatientEntity;
import com.erp.system.persistence.entity.PaymentEntity;
import com.erp.system.persistence.entity.TherapyAssignmentEntity;
import com.erp.system.persistence.entity.TherapySessionEntity;
import com.erp.system.persistence.repository.*;
import com.erp.system.service.therapy.TherapyAssignmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TherapyAssignmentServiceImpl implements TherapyAssignmentService {

    private final TherapyAssignmentRepository therapyAssignmentRepository;
    private final TherapyAssignmentCustomRepository therapyAssignmentCustomRepository;
    private final TherapySessionRepository therapySessionRepository;
    private final TherapyAssignmentMapper therapyAssignmentMapper;
    
    private final PatientRepository patientRepository;
    private final TherapyRepository therapyRepository;
    private final PackageRepository packageRepository;
    private final PackageTherapyRepository packageTherapyRepository;
    private final InvoiceRepository invoiceRepository;
    private final PaymentRepository paymentRepository;

    @Transactional
    @Override
    public Mono<ApiResponse> assignTherapyOrPackage(CreateTherapyAssignmentRequest request) {
        return patientRepository.findById(request.getPatientId())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.PATIENT_NOT_FOUND)))
                .flatMap(patient -> {
                    LocalDate assignedDate = request.getAssignedDate() != null ? request.getAssignedDate() : LocalDate.now();
                    LocalTime assignedTime = request.getAssignedTime() != null ? request.getAssignedTime() : LocalTime.now().withNano(0);
                    BigDecimal doctorFees = request.getDoctorFees() != null ? request.getDoctorFees() : BigDecimal.ZERO;
                    
                    if ("Standalone".equalsIgnoreCase(request.getAssignmentType())) {
                        List<TherapyAssignmentItemRequest> items = new ArrayList<>();
                        if (request.getItems() != null && !request.getItems().isEmpty()) {
                            items.addAll(request.getItems());
                        } else if (request.getTherapyIds() != null && !request.getTherapyIds().isEmpty()) {
                            for (UUID tid : request.getTherapyIds()) {
                                items.add(TherapyAssignmentItemRequest.builder().therapyId(tid).sessions(1).build());
                            }
                        } else if (request.getTherapyId() != null) {
                            items.add(TherapyAssignmentItemRequest.builder().therapyId(request.getTherapyId()).sessions(1).build());
                        } else {
                            return Mono.error(new ResourceNotFoundException(MessageKeyConstants.THERAPY_NOT_FOUND));
                        }

                        return Flux.fromIterable(items)
                                .concatMap(item -> therapyRepository.findById(item.getTherapyId())
                                        .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.THERAPY_NOT_FOUND)))
                                        .flatMap(therapy -> {
                                             TherapyAssignmentEntity assignment = new TherapyAssignmentEntity();
                                             assignment.setPatientId(patient.getUuid());
                                             assignment.setAssignmentType("Standalone");
                                             assignment.setTherapyId(therapy.getUuid());
                                             assignment.setDoctorFees(doctorFees);
                                             assignment.setUserId(request.getUserId());
                                             assignment.setStatus("Active");
                                             assignment.setAssignedDate(assignedDate);
                                             assignment.setAssignedTime(assignedTime);
                                             assignment.setActive(true);
                                             assignment.setIsDelete(false);
                                             assignment.setCreatedAt(LocalDateTime.now());
                                             assignment.setModifiedAt(LocalDateTime.now());

                                            int sessionCount = item.getSessions() != null && item.getSessions() > 0 ? item.getSessions() : 1;
                                            BigDecimal unitPrice = item.getPrice() != null ? item.getPrice() : (therapy.getPrice() != null ? therapy.getPrice() : BigDecimal.ZERO);
                                            BigDecimal itemRevenue = unitPrice.multiply(BigDecimal.valueOf(sessionCount));

                                            return therapyAssignmentRepository.save(assignment)
                                                    .flatMap(savedAssignment -> {
                                                        List<TherapySessionEntity> sessions = new ArrayList<>();
                                                        for (int i = 1; i <= sessionCount; i++) {
                                                            TherapySessionEntity session = new TherapySessionEntity();
                                                            session.setPatientId(patient.getUuid());
                                                            session.setTherapyAssignmentId(savedAssignment.getUuid());
                                                            session.setTherapyId(therapy.getUuid());
                                                            session.setSessionNumber(i);
                                                            session.setSessionDate(assignedDate);
                                                            session.setSessionTime(assignedTime);
                                                            session.setUserId(request.getUserId());
                                                            session.setStatus("Pending");
                                                            session.setActive(true);
                                                            session.setIsDelete(false);
                                                            session.setCreatedAt(LocalDateTime.now());
                                                            session.setModifiedAt(LocalDateTime.now());
                                                            sessions.add(session);
                                                        }
                                                        if (sessionCount == 1) {
                                                            return therapySessionRepository.save(sessions.get(0)).thenReturn(itemRevenue);
                                                        } else {
                                                            return therapySessionRepository.saveAll(sessions).collectList().thenReturn(itemRevenue);
                                                        }
                                                    });
                                        }))
                                .reduce(BigDecimal.ZERO, BigDecimal::add)
                                .map(therapyRevenue -> therapyRevenue.add(doctorFees))
                                .flatMap(totalRevenue -> recordRevenue(patient, assignedDate, totalRevenue, "Standalone Therapy Assignment Revenue", request.getUserId()));
                    } else if ("Package".equalsIgnoreCase(request.getAssignmentType())) {
                        if (request.getPackageId() == null) {
                            return Mono.error(new ResourceNotFoundException(MessageKeyConstants.PACKAGE_NOT_FOUND));
                        }
                        return packageRepository.findById(request.getPackageId())
                                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.PACKAGE_NOT_FOUND)))
                                .flatMap(pkg -> {
                                    TherapyAssignmentEntity assignment = therapyAssignmentMapper.toEntity(request);
                                    assignment.setDoctorFees(doctorFees);
                                    assignment.setUserId(request.getUserId());
                                    assignment.setStatus("Active");
                                    assignment.setAssignedDate(assignedDate);
                                    assignment.setAssignedTime(assignedTime);
                                    assignment.setActive(true);
                                    assignment.setIsDelete(false);
                                    assignment.setCreatedAt(LocalDateTime.now());
                                    assignment.setModifiedAt(LocalDateTime.now());
                                    
                                    BigDecimal pkgRevenue = (pkg.getPrice() != null ? pkg.getPrice() : BigDecimal.ZERO).add(doctorFees);

                                    return therapyAssignmentRepository.save(assignment)
                                            .flatMap(savedAssignment -> packageTherapyRepository.findAllByPackageIdAndIsDeleteFalse(pkg.getUuid())
                                                    .collectList()
                                                    .flatMap(mappings -> {
                                                        List<TherapySessionEntity> sessions = new ArrayList<>();
                                                        for (var mapping : mappings) {
                                                            int qty = mapping.getQuantity() != null && mapping.getQuantity() > 0 ? mapping.getQuantity() : 1;
                                                            for (int i = 1; i <= qty; i++) {
                                                                TherapySessionEntity session = new TherapySessionEntity();
                                                                session.setPatientId(patient.getUuid());
                                                                session.setTherapyAssignmentId(savedAssignment.getUuid());
                                                                session.setTherapyId(mapping.getTherapyId());
                                                                session.setSessionNumber(i);
                                                                session.setSessionDate(assignedDate);
                                                                session.setSessionTime(assignedTime);
                                                                session.setUserId(request.getUserId());
                                                                session.setStatus("Pending");
                                                                session.setActive(true);
                                                                session.setIsDelete(false);
                                                                session.setCreatedAt(LocalDateTime.now());
                                                                session.setModifiedAt(LocalDateTime.now());
                                                                sessions.add(session);
                                                            }
                                                        }
                                                        if (sessions.isEmpty()) {
                                                            return recordRevenue(patient, assignedDate, pkgRevenue, "Package: " + pkg.getPackageName(), request.getUserId());
                                                        }
                                                        return therapySessionRepository.saveAll(sessions).collectList()
                                                                .then(recordRevenue(patient, assignedDate, pkgRevenue, "Package: " + pkg.getPackageName(), request.getUserId()));
                                                    }));
                                });
                    } else {
                        return Mono.error(new IllegalArgumentException("Invalid assignment type. Must be 'Standalone' or 'Package'."));
                    }
                })
                .thenReturn(new ApiResponse());
    }

    private Mono<Void> recordRevenue(PatientEntity patient, LocalDate assignedDate, BigDecimal totalAmount, String notes, UUID userId) {
        if (totalAmount == null || totalAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return Mono.empty();
        }
        InvoiceEntity invoice = new InvoiceEntity();
        invoice.setPatientId(patient.getUuid());
        invoice.setInvoiceNumber("INV-" + System.currentTimeMillis() + "-" + (int)(Math.random() * 1000));
        invoice.setIssueDate(assignedDate);
        invoice.setDueDate(assignedDate);
        invoice.setSubtotal(totalAmount);
        invoice.setTax(BigDecimal.ZERO);
        invoice.setDiscount(BigDecimal.ZERO);
        invoice.setTotalAmount(totalAmount);
        invoice.setAmountPaid(totalAmount);
        invoice.setStatus("PAID");
        invoice.setNotes(notes);
        invoice.setActive(true);
        invoice.setIsDelete(false);
        invoice.setUserId(userId != null ? userId : patient.getUserId());
        invoice.setCreatedAt(LocalDateTime.now());
        invoice.setModifiedAt(LocalDateTime.now());

        return invoiceRepository.save(invoice)
                .flatMap(savedInvoice -> {
                    PaymentEntity payment = new PaymentEntity();
                    payment.setInvoiceId(savedInvoice.getUuid());
                    payment.setPatientId(patient.getUuid());
                    payment.setPaymentDate(LocalDateTime.now());
                    payment.setAmount(totalAmount);
                    payment.setPaymentMethod("UPI");
                    payment.setStatus("COMPLETED");
                    payment.setActive(true);
                    payment.setIsDelete(false);
                    payment.setUserId(userId != null ? userId : patient.getUserId());
                    payment.setCreatedAt(LocalDateTime.now());
                    payment.setModifiedAt(LocalDateTime.now());
                    return paymentRepository.save(payment);
                })
                .then();
    }

    @Override
    public Mono<ApiGetResponse> getAllAssignments(UUID patientId, String search, UUID userId, int page, int size) {
        return therapyAssignmentCustomRepository.getAssignmentList(patientId, search, userId, page, size)
                .map(pageData -> {
                    ApiGetResponse apiGetResponse = new ApiGetResponse();
                    apiGetResponse.setResult(pageData.getContent());
                    apiGetResponse.setTotalElements(pageData.getTotalElements());
                    apiGetResponse.setNoOfElements(pageData.getNumberOfElements());
                    apiGetResponse.setNoOfPages(pageData.getTotalPages());
                    return apiGetResponse;
                });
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
