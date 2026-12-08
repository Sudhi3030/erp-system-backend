package com.erp.system.service.therapy.impl;

import com.erp.system.constants.MessageKeyConstants;
import com.erp.system.exception.ResourceNotFoundException;
import com.erp.system.mapper.TherapyAssignmentMapper;
import com.erp.system.payload.request.CreateTherapyAssignmentRequest;
import com.erp.system.payload.request.TherapyAssignmentItemRequest;
import com.erp.system.payload.request.TherapyAssignmentMedicineRequest;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import com.erp.system.payload.response.TherapyAssignmentResponse;
import com.erp.system.persistence.custom.repository.TherapyAssignmentCustomRepository;
import com.erp.system.persistence.entity.*;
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
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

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
    private final MedicineRepository medicineRepository;
    private final MedicineBatchRepository medicineBatchRepository;
    private final PatientMedicineIssueRepository medicineIssueRepository;
    private final PatientMedicineIssueItemRepository medicineIssueItemRepository;
    private final MedicineStockMovementRepository medicineStockMovementRepository;
    private final InvoiceRepository invoiceRepository;
    private final PaymentRepository paymentRepository;

    private static class ProcessedMedicinesSummary {
        UUID primaryMedicineId;
        int totalQuantity;
        BigDecimal totalRevenue = BigDecimal.ZERO;
        UUID issueId;
    }

    @Transactional
    @Override
    public Mono<ApiResponse> assignTherapyOrPackage(CreateTherapyAssignmentRequest request) {
        return patientRepository.findById(request.getPatientId())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.PATIENT_NOT_FOUND)))
                .flatMap(patient -> {
                    LocalDate assignedDate = request.getAssignedDate() != null ? request.getAssignedDate() : LocalDate.now();
                    LocalTime assignedTime = request.getAssignedTime() != null ? request.getAssignedTime() : LocalTime.now().withNano(0);
                    BigDecimal doctorFees = request.getDoctorFees() != null ? request.getDoctorFees() : BigDecimal.ZERO;

                    return processAssignedMedicines(patient, request, assignedDate)
                            .flatMap(medSummary -> {
                                if ("Standalone".equalsIgnoreCase(request.getAssignmentType()) || "Medicine".equalsIgnoreCase(request.getAssignmentType())) {
                                    List<TherapyAssignmentItemRequest> items = new ArrayList<>();
                                    if (request.getItems() != null && !request.getItems().isEmpty()) {
                                        for (TherapyAssignmentItemRequest it : request.getItems()) {
                                            if (it.getTherapyId() != null) {
                                                items.add(it);
                                            }
                                        }
                                    } else if (request.getTherapyIds() != null && !request.getTherapyIds().isEmpty()) {
                                        for (UUID tid : request.getTherapyIds()) {
                                            items.add(TherapyAssignmentItemRequest.builder().therapyId(tid).sessions(1).build());
                                        }
                                    } else if (request.getTherapyId() != null) {
                                        items.add(TherapyAssignmentItemRequest.builder().therapyId(request.getTherapyId()).sessions(1).build());
                                    }

                                    if (items.isEmpty()) {
                                        if (medSummary.primaryMedicineId != null || medSummary.totalRevenue.compareTo(BigDecimal.ZERO) > 0) {
                                            TherapyAssignmentEntity assignment = new TherapyAssignmentEntity();
                                            assignment.setPatientId(patient.getUuid());
                                            assignment.setAssignmentType(request.getAssignmentType());
                                            assignment.setMedicineId(medSummary.primaryMedicineId);
                                            assignment.setMedicineQuantity(medSummary.totalQuantity);
                                            assignment.setMedicinePrice(medSummary.totalRevenue);
                                            assignment.setDoctorFees(doctorFees);
                                            assignment.setUserId(request.getUserId());
                                            assignment.setStatus("Active");
                                            assignment.setAssignedDate(assignedDate);
                                            assignment.setAssignedTime(assignedTime);
                                            assignment.setActive(true);
                                            assignment.setIsDelete(false);
                                            assignment.setCreatedAt(LocalDateTime.now());
                                            assignment.setModifiedAt(LocalDateTime.now());

                                            BigDecimal totalRevenue = medSummary.totalRevenue.add(doctorFees);
                                            return therapyAssignmentRepository.save(assignment)
                                                    .then(recordRevenue(patient, assignedDate, totalRevenue, "Standalone Therapy & Medicine Assignment Revenue", request.getUserId(), medSummary.issueId));
                                        }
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
                                                        assignment.setMedicineId(medSummary.primaryMedicineId);
                                                        assignment.setMedicineQuantity(medSummary.totalQuantity);
                                                        assignment.setMedicinePrice(medSummary.totalRevenue);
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
                                            .map(therapyRevenue -> therapyRevenue.add(medSummary.totalRevenue).add(doctorFees))
                                            .flatMap(totalRevenue -> recordRevenue(patient, assignedDate, totalRevenue, "Standalone Therapy Assignment Revenue", request.getUserId(), medSummary.issueId));
                                } else if ("Package".equalsIgnoreCase(request.getAssignmentType())) {
                                    if (request.getPackageId() == null) {
                                        return Mono.error(new ResourceNotFoundException(MessageKeyConstants.PACKAGE_NOT_FOUND));
                                    }
                                    return packageRepository.findById(request.getPackageId())
                                            .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.PACKAGE_NOT_FOUND)))
                                            .flatMap(pkg -> {
                                                TherapyAssignmentEntity assignment = therapyAssignmentMapper.toEntity(request);
                                                assignment.setMedicineId(medSummary.primaryMedicineId);
                                                assignment.setMedicineQuantity(medSummary.totalQuantity);
                                                assignment.setMedicinePrice(medSummary.totalRevenue);
                                                assignment.setDoctorFees(doctorFees);
                                                assignment.setUserId(request.getUserId());
                                                assignment.setStatus("Active");
                                                assignment.setAssignedDate(assignedDate);
                                                assignment.setAssignedTime(assignedTime);
                                                assignment.setActive(true);
                                                assignment.setIsDelete(false);
                                                assignment.setCreatedAt(LocalDateTime.now());
                                                assignment.setModifiedAt(LocalDateTime.now());
                                                
                                                BigDecimal pkgRevenue = (pkg.getPrice() != null ? pkg.getPrice() : BigDecimal.ZERO)
                                                        .add(medSummary.totalRevenue)
                                                        .add(doctorFees);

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
                                                                        return recordRevenue(patient, assignedDate, pkgRevenue, "Package: " + pkg.getPackageName(), request.getUserId(), medSummary.issueId);
                                                                    }
                                                                    return therapySessionRepository.saveAll(sessions).collectList()
                                                                            .then(recordRevenue(patient, assignedDate, pkgRevenue, "Package: " + pkg.getPackageName(), request.getUserId(), medSummary.issueId));
                                                                }));
                                            });
                                } else {
                                    return Mono.error(new IllegalArgumentException("Invalid assignment type. Must be 'Standalone' or 'Package'."));
                                }
                            });
                })
                .thenReturn(new ApiResponse());
    }

    private Mono<ProcessedMedicinesSummary> processAssignedMedicines(
            PatientEntity patient, CreateTherapyAssignmentRequest request, LocalDate assignedDate) {

        List<TherapyAssignmentMedicineRequest> medRequests = new ArrayList<>();
        if (request.getMedicines() != null && !request.getMedicines().isEmpty()) {
            medRequests.addAll(request.getMedicines());
        } else if (request.getMedicineItems() != null && !request.getMedicineItems().isEmpty()) {
            medRequests.addAll(request.getMedicineItems());
        } else if (request.getMedicineIds() != null && !request.getMedicineIds().isEmpty()) {
            for (UUID mid : request.getMedicineIds()) {
                medRequests.add(TherapyAssignmentMedicineRequest.builder().medicineId(mid).quantity(1).build());
            }
        } else if (request.getMedicineId() != null) {
            medRequests.add(TherapyAssignmentMedicineRequest.builder()
                    .medicineId(request.getMedicineId())
                    .quantity(request.getMedicineQuantity() != null && request.getMedicineQuantity() > 0 ? request.getMedicineQuantity() : 1)
                    .price(request.getMedicinePrice() != null ? request.getMedicinePrice() : request.getMedicineFees())
                    .build());
        }

        if (request.getItems() != null) {
            for (TherapyAssignmentItemRequest item : request.getItems()) {
                if (item.getMedicineId() != null) {
                    medRequests.add(TherapyAssignmentMedicineRequest.builder()
                            .medicineId(item.getMedicineId())
                            .quantity(item.getQuantity() != null && item.getQuantity() > 0 ? item.getQuantity() : 1)
                            .price(item.getMedicinePrice() != null ? item.getMedicinePrice() : item.getPrice())
                            .build());
                }
            }
        }

        ProcessedMedicinesSummary emptySummary = new ProcessedMedicinesSummary();
        if (medRequests.isEmpty()) {
            BigDecimal directMedFee = request.getMedicinePrice() != null ? request.getMedicinePrice()
                    : (request.getMedicineFees() != null ? request.getMedicineFees() : BigDecimal.ZERO);
            emptySummary.totalRevenue = directMedFee;
            emptySummary.totalQuantity = request.getMedicineQuantity() != null ? request.getMedicineQuantity() : 0;
            return Mono.just(emptySummary);
        }

        String issueNumber = "ISS-" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"))
                + "-" + ThreadLocalRandom.current().nextInt(1000, 9999);

        PatientMedicineIssueEntity issueEntity = new PatientMedicineIssueEntity();
        issueEntity.setIssueNumber(issueNumber);
        issueEntity.setPatientId(patient.getUuid());
        issueEntity.setIssueDate(assignedDate);
        issueEntity.setTotalAmount(BigDecimal.ZERO);
        issueEntity.setTotalCogs(BigDecimal.ZERO);
        issueEntity.setStatus("COMPLETED");
        issueEntity.setNotes("Medicine assigned with Therapy Assignment");
        issueEntity.setActive(true);
        issueEntity.setIsDelete(false);
        issueEntity.setUserId(request.getUserId());
        issueEntity.setCreatedBy(request.getUserId());
        issueEntity.setModifiedBy(request.getUserId());
        issueEntity.setCreatedAt(LocalDateTime.now());
        issueEntity.setModifiedAt(LocalDateTime.now());

        Mono<PatientMedicineIssueEntity> saveIssueMono = medicineIssueRepository.save(issueEntity);
        if (saveIssueMono == null) {
            saveIssueMono = Mono.just(issueEntity);
        }

        return saveIssueMono.flatMap(savedIssue -> Flux.fromIterable(medRequests)
                .filter(mr -> mr.getMedicineId() != null)
                .concatMap(mr -> {
                    Mono<MedicineEntity> findMed = medicineRepository.findById(mr.getMedicineId());
                    if (findMed == null) {
                        findMed = medicineRepository.findByUuidAndIsDeleteFalse(mr.getMedicineId());
                    }
                    if (findMed == null) {
                        return Mono.empty();
                    }
                    return findMed.switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.MEDICINE_NOT_FOUND)))
                            .flatMap(med -> {
                                int qty = mr.getQuantity() != null && mr.getQuantity() > 0 ? mr.getQuantity() : 1;
                                BigDecimal defaultMedPrice = med.getSellingPrice() != null && med.getSellingPrice().compareTo(BigDecimal.ZERO) > 0
                                        ? med.getSellingPrice()
                                        : (med.getPurchasePrice() != null ? med.getPurchasePrice() : BigDecimal.ZERO);
                                BigDecimal unitPrice = mr.getPrice() != null ? mr.getPrice()
                                        : (mr.getUnitPrice() != null ? mr.getUnitPrice() : defaultMedPrice);
                                BigDecimal costPrice = med.getPurchasePrice() != null ? med.getPurchasePrice() : BigDecimal.ZERO;
                                BigDecimal itemTotal = unitPrice.multiply(BigDecimal.valueOf(qty));
                                BigDecimal itemCogs = costPrice.multiply(BigDecimal.valueOf(qty));

                                Mono<Integer> deductMed = medicineRepository.deductMedicineStock(med.getUuid(), qty);
                                Mono<Void> deductMedMono = deductMed != null ? deductMed.then() : Mono.empty();

                                var batchFlux = medicineBatchRepository.findByMedicineIdAndActiveTrueAndIsDeleteFalseAndAvailableQuantityGreaterThanOrderByExpiryDateAsc(med.getUuid(), 0);
                                Mono<UUID> batchDeductMono = (batchFlux != null ? batchFlux.collectList() : Mono.just(List.<MedicineBatchEntity>of()))
                                        .flatMap(batches -> {
                                            if (batches.isEmpty()) {
                                                return Mono.empty();
                                            }
                                            int remaining = qty;
                                            List<Mono<Integer>> deductions = new ArrayList<>();
                                            UUID firstBatchId = null;
                                            for (MedicineBatchEntity batch : batches) {
                                                if (remaining <= 0) break;
                                                int avail = batch.getAvailableQuantity() != null ? batch.getAvailableQuantity() : 0;
                                                if (avail <= 0) continue;
                                                int take = Math.min(avail, remaining);
                                                if (firstBatchId == null) {
                                                    firstBatchId = batch.getUuid();
                                                }
                                                Mono<Integer> bDeduct = medicineBatchRepository.deductStock(batch.getUuid(), take);
                                                if (bDeduct != null) {
                                                    deductions.add(bDeduct);
                                                }
                                                remaining -= take;
                                            }
                                            if (firstBatchId == null) {
                                                return Mono.empty();
                                            }
                                            UUID finalFirstBatchId = firstBatchId;
                                            return Flux.concat(deductions).then(Mono.just(finalFirstBatchId));
                                        });

                                return deductMedMono.then(batchDeductMono.defaultIfEmpty(new UUID(0L, 0L)))
                                        .flatMap(batchUuid -> {
                                            UUID actualBatchId = (batchUuid.getMostSignificantBits() == 0L && batchUuid.getLeastSignificantBits() == 0L) ? null : batchUuid;

                                            PatientMedicineIssueItemEntity issueItem = new PatientMedicineIssueItemEntity();
                                            issueItem.setIssueId(savedIssue.getUuid());
                                            issueItem.setMedicineId(med.getUuid());
                                            issueItem.setBatchId(actualBatchId);
                                            issueItem.setQuantity(qty);
                                            issueItem.setUnitPrice(unitPrice);
                                            issueItem.setCostPrice(costPrice);
                                            issueItem.setTotalPrice(itemTotal);
                                            issueItem.setActive(true);
                                            issueItem.setIsDelete(false);
                                            issueItem.setUserId(request.getUserId());
                                            issueItem.setCreatedBy(request.getUserId());
                                            issueItem.setModifiedBy(request.getUserId());
                                            issueItem.setCreatedAt(LocalDateTime.now());
                                            issueItem.setModifiedAt(LocalDateTime.now());

                                            Mono<PatientMedicineIssueItemEntity> saveItem = medicineIssueItemRepository.save(issueItem);
                                            Mono<Void> saveItemMono = saveItem != null ? saveItem.then() : Mono.empty();

                                            int currentMedStock = Math.max(
                                                    med.getTotalStock() != null ? med.getTotalStock() : 0,
                                                    med.getStock() != null ? med.getStock() : 0
                                            );
                                            MedicineStockMovementEntity movement = new MedicineStockMovementEntity();
                                            movement.setMedicineId(med.getUuid());
                                            movement.setBatchId(actualBatchId);
                                            movement.setMovementType("PATIENT_ISSUE");
                                            movement.setQuantity(-qty);
                                            movement.setBalanceAfter(Math.max(0, currentMedStock - qty));
                                            movement.setUnitPrice(unitPrice);
                                            movement.setReferenceId(savedIssue.getUuid());
                                            movement.setReferenceType("THERAPY_ASSIGNMENT");
                                            movement.setReason("Issued with therapy assignment # " + issueNumber);
                                            movement.setActive(true);
                                            movement.setIsDelete(false);
                                            movement.setUserId(request.getUserId());
                                            movement.setCreatedBy(request.getUserId());
                                            movement.setModifiedBy(request.getUserId());
                                            movement.setCreatedAt(LocalDateTime.now());
                                            movement.setModifiedAt(LocalDateTime.now());

                                            Mono<MedicineStockMovementEntity> saveMove = medicineStockMovementRepository.save(movement);
                                            Mono<Void> saveMoveMono = saveMove != null ? saveMove.then() : Mono.empty();

                                            ProcessedMedicinesSummary itemSummary = new ProcessedMedicinesSummary();
                                            itemSummary.primaryMedicineId = med.getUuid();
                                            itemSummary.totalQuantity = qty;
                                            itemSummary.totalRevenue = itemTotal;

                                            return saveItemMono.then(saveMoveMono)
                                                    .thenReturn(new Object[]{itemSummary, itemCogs});
                                        });
                            });
                })
                .collectList()
                .flatMap(results -> {
                    ProcessedMedicinesSummary finalSummary = new ProcessedMedicinesSummary();
                    BigDecimal totalCogs = BigDecimal.ZERO;
                    for (Object[] pair : results) {
                        ProcessedMedicinesSummary s = (ProcessedMedicinesSummary) pair[0];
                        BigDecimal cogs = (BigDecimal) pair[1];
                        if (finalSummary.primaryMedicineId == null) {
                            finalSummary.primaryMedicineId = s.primaryMedicineId;
                        }
                        finalSummary.totalQuantity += s.totalQuantity;
                        finalSummary.totalRevenue = finalSummary.totalRevenue.add(s.totalRevenue);
                        totalCogs = totalCogs.add(cogs);
                    }
                    finalSummary.issueId = savedIssue.getUuid();

                    savedIssue.setTotalAmount(finalSummary.totalRevenue);
                    savedIssue.setTotalCogs(totalCogs);
                    savedIssue.setModifiedAt(LocalDateTime.now());
                    Mono<PatientMedicineIssueEntity> updateIssue = medicineIssueRepository.save(savedIssue);
                    if (updateIssue != null) {
                        return updateIssue.thenReturn(finalSummary);
                    }
                    return Mono.just(finalSummary);
                }));
    }

    private Mono<Void> recordRevenue(PatientEntity patient, LocalDate assignedDate, BigDecimal totalAmount, String notes, UUID userId, UUID medicineIssueId) {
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
                    Mono<Void> linkIssueMono = Mono.empty();
                    if (medicineIssueId != null && savedInvoice.getUuid() != null) {
                        Mono<PatientMedicineIssueEntity> findIssue = medicineIssueRepository.findById(medicineIssueId);
                        if (findIssue != null) {
                            linkIssueMono = findIssue.flatMap(iss -> {
                                iss.setInvoiceId(savedInvoice.getUuid());
                                iss.setModifiedAt(LocalDateTime.now());
                                Mono<PatientMedicineIssueEntity> saveIss = medicineIssueRepository.save(iss);
                                return saveIss != null ? saveIss.then() : Mono.empty();
                            });
                        }
                    }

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
                    return linkIssueMono.then(paymentRepository.save(payment));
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
                    Mono<String> medicineNameMono = ta.getMedicineId() != null
                            ? (medicineRepository.findById(ta.getMedicineId()) != null
                                ? medicineRepository.findById(ta.getMedicineId()).map(m -> m.getMedicineName()).defaultIfEmpty("")
                                : Mono.just(""))
                            : Mono.just("");
                    return Mono.zip(patientNameMono, therapyNameMono, packageNameMono, medicineNameMono)
                            .map(tuple -> {
                                TherapyAssignmentResponse resp = therapyAssignmentMapper.toResponse(ta);
                                resp.setPatientName(tuple.getT1());
                                resp.setTherapyName(tuple.getT2());
                                resp.setPackageName(tuple.getT3());
                                resp.setMedicineName(tuple.getT4());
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
