package com.erp.system.service.medicine.impl;

import com.erp.system.constants.MessageKeyConstants;
import com.erp.system.exception.BadRequestException;
import com.erp.system.exception.ResourceNotFoundException;
import com.erp.system.payload.request.CreateMedicineIssueRequest;
import com.erp.system.payload.request.MedicineIssueItemRequest;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import com.erp.system.payload.response.MedicineIssueResponse;
import com.erp.system.persistence.custom.repository.MedicineCustomRepository;
import com.erp.system.persistence.entity.*;
import com.erp.system.persistence.repository.*;
import com.erp.system.service.medicine.MedicineIssueService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
@Slf4j
public class MedicineIssueServiceImpl implements MedicineIssueService {

    private final PatientRepository patientRepository;
    private final MedicineRepository medicineRepository;
    private final MedicineBatchRepository batchRepository;
    private final PatientMedicineIssueRepository issueRepository;
    private final PatientMedicineIssueItemRepository issueItemRepository;
    private final MedicineStockMovementRepository movementRepository;
    private final InvoiceRepository invoiceRepository;
    private final PaymentRepository paymentRepository;
    private final MedicineCustomRepository medicineCustomRepository;

    private static class AllocatedItem {
        UUID medicineId;
        UUID batchId;
        int quantity;
        BigDecimal unitPrice;
        BigDecimal costPrice;
        BigDecimal totalPrice;
    }

    @Override
    @Transactional
    public Mono<ApiResponse> issueMedicine(CreateMedicineIssueRequest request) {
        return patientRepository.findById(request.getPatientId())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.PATIENT_NOT_FOUND)))
                .flatMap(patient -> {
                    LocalDate issueDate = request.getIssueDate() != null ? request.getIssueDate() : LocalDate.now();
                    String issueNumber = generateIssueNumber();

                    return Flux.fromIterable(request.getItems())
                            .concatMap(itemReq -> allocateItem(itemReq, issueDate))
                            .collectList()
                            .flatMap(allocatedItemsList -> {
                                if (allocatedItemsList.isEmpty()) {
                                    return Mono.error(new BadRequestException(MessageKeyConstants.ITEMS_ARE_REQUIRED));
                                }

                                List<AllocatedItem> allAllocations = new ArrayList<>();
                                for (List<AllocatedItem> subList : allocatedItemsList) {
                                    allAllocations.addAll(subList);
                                }

                                BigDecimal totalAmount = BigDecimal.ZERO;
                                BigDecimal totalCogs = BigDecimal.ZERO;
                                for (AllocatedItem alloc : allAllocations) {
                                    totalAmount = totalAmount.add(alloc.totalPrice);
                                    totalCogs = totalCogs.add(alloc.costPrice.multiply(BigDecimal.valueOf(alloc.quantity)));
                                }

                                BigDecimal finalTotalAmount = totalAmount;
                                BigDecimal finalTotalCogs = totalCogs;

                                PatientMedicineIssueEntity issue = new PatientMedicineIssueEntity();
                                issue.setIssueNumber(issueNumber);
                                issue.setPatientId(patient.getUuid());
                                issue.setConsultationId(request.getConsultationId());
                                issue.setIssueDate(issueDate);
                                issue.setTotalAmount(finalTotalAmount);
                                issue.setTotalCogs(finalTotalCogs);
                                issue.setStatus("COMPLETED");
                                issue.setNotes(request.getNotes());
                                issue.setActive(true);
                                issue.setIsDelete(false);
                                issue.setUserId(request.getUserId());
                                issue.setCreatedBy(request.getUserId());
                                issue.setModifiedBy(request.getUserId());
                                issue.setCreatedAt(LocalDateTime.now());
                                issue.setModifiedAt(LocalDateTime.now());

                                return issueRepository.save(issue)
                                        .flatMap(savedIssue -> Flux.fromIterable(allAllocations)
                                                .concatMap(alloc -> saveIssueItemAndMovement(savedIssue, alloc, request.getUserId()))
                                                .then(Mono.defer(() -> {
                                                    if (Boolean.TRUE.equals(request.getCreateInvoice())) {
                                                        return createInvoiceAndPayment(patient, savedIssue, finalTotalAmount, request);
                                                    }
                                                    return Mono.just(savedIssue);
                                                }))
                                                .map(finalIssue -> {
                                                    ApiResponse res = new ApiResponse();
                                                    res.setStatus(true);
                                                    res.setMessage("Medicines issued successfully with issue number: " + issueNumber);
                                                    return res;
                                                }));
                            });
                });
    }

    private Mono<List<AllocatedItem>> allocateItem(MedicineIssueItemRequest itemReq, LocalDate issueDate) {
        if (itemReq.getBatchId() != null) {
            return batchRepository.findByUuidAndIsDeleteFalse(itemReq.getBatchId())
                    .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.BATCH_NOT_FOUND)))
                    .flatMap(batch -> {
                        if (batch.getExpiryDate() != null && batch.getExpiryDate().isBefore(issueDate)) {
                            return Mono.error(new BadRequestException(MessageKeyConstants.BATCH_EXPIRED));
                        }
                        if (batch.getAvailableQuantity() < itemReq.getQuantity()) {
                            return Mono.error(new BadRequestException(MessageKeyConstants.INSUFFICIENT_STOCK));
                        }

                        BigDecimal batchPrice = batch.getSellingPrice() != null && batch.getSellingPrice().compareTo(BigDecimal.ZERO) > 0
                                ? batch.getSellingPrice()
                                : (batch.getPurchasePrice() != null ? batch.getPurchasePrice() : BigDecimal.ZERO);
                        BigDecimal unitPrice = itemReq.getUnitPrice() != null && itemReq.getUnitPrice().compareTo(BigDecimal.ZERO) > 0
                                ? itemReq.getUnitPrice()
                                : batchPrice;

                        AllocatedItem alloc = new AllocatedItem();
                        alloc.medicineId = itemReq.getMedicineId();
                        alloc.batchId = batch.getUuid();
                        alloc.quantity = itemReq.getQuantity();
                        alloc.unitPrice = unitPrice;
                        alloc.costPrice = batch.getPurchasePrice() != null ? batch.getPurchasePrice() : BigDecimal.ZERO;
                        alloc.totalPrice = unitPrice.multiply(BigDecimal.valueOf(itemReq.getQuantity()));

                        return Mono.just(List.of(alloc));
                    });
        } else {
            return batchRepository.findByMedicineIdAndActiveTrueAndIsDeleteFalseAndAvailableQuantityGreaterThanOrderByExpiryDateAsc(
                            itemReq.getMedicineId(), 0)
                    .filter(b -> b.getExpiryDate() == null || !b.getExpiryDate().isBefore(issueDate))
                    .collectList()
                    .flatMap(batches -> {
                        int existingBatchAvail = batches.stream()
                                .mapToInt(b -> b.getAvailableQuantity() != null ? b.getAvailableQuantity() : 0)
                                .sum();
                        if (existingBatchAvail < itemReq.getQuantity()) {
                            Mono<MedicineEntity> medMono = medicineRepository.findByUuidAndIsDeleteFalse(itemReq.getMedicineId());
                            if (medMono != null) {
                                return medMono.flatMap(med -> {
                                    int medStock = Math.max(
                                            med.getTotalStock() != null ? med.getTotalStock() : 0,
                                            med.getStock() != null ? med.getStock() : 0
                                    );
                                    if (medStock >= itemReq.getQuantity() && medStock > existingBatchAvail) {
                                        int missingQty = medStock - existingBatchAvail;
                                        BigDecimal purchasePrice = med.getPurchasePrice() != null ? med.getPurchasePrice() : BigDecimal.ZERO;
                                        BigDecimal sellingPrice = med.getSellingPrice() != null && med.getSellingPrice().compareTo(BigDecimal.ZERO) > 0
                                                ? med.getSellingPrice()
                                                : purchasePrice;

                                        MedicineBatchEntity autoBatch = new MedicineBatchEntity();
                                        autoBatch.setMedicineId(med.getUuid());
                                        autoBatch.setBatchNumber("BATCH-AUTO-" + med.getUuid().toString().substring(0, 8).toUpperCase());
                                        autoBatch.setExpiryDate(LocalDate.now().plusYears(2));
                                        autoBatch.setManufacturingDate(LocalDate.now());
                                        autoBatch.setPurchasePrice(purchasePrice);
                                        autoBatch.setSellingPrice(sellingPrice);
                                        autoBatch.setInitialQuantity(missingQty);
                                        autoBatch.setAvailableQuantity(missingQty);
                                        autoBatch.setPurchaseReference("AUTO_BATCH_FROM_STOCK");
                                        autoBatch.setActive(true);
                                        autoBatch.setIsDelete(false);
                                        autoBatch.setCreatedAt(LocalDateTime.now());
                                        autoBatch.setModifiedAt(LocalDateTime.now());
                                        return batchRepository.save(autoBatch).map(savedBatch -> {
                                            List<MedicineBatchEntity> combined = new ArrayList<>(batches);
                                            combined.add(savedBatch);
                                            return combined;
                                        });
                                    }
                                    return Mono.just(batches);
                                }).defaultIfEmpty(batches);
                            }
                        }
                        return Mono.just(batches);
                    })
                    .flatMap(batches -> {
                        int remainingToFulfill = itemReq.getQuantity();
                        int totalAvail = batches.stream().mapToInt(MedicineBatchEntity::getAvailableQuantity).sum();

                        if (totalAvail < remainingToFulfill) {
                            return Mono.error(new BadRequestException(MessageKeyConstants.INSUFFICIENT_STOCK));
                        }

                        List<AllocatedItem> allocations = new ArrayList<>();
                        for (MedicineBatchEntity batch : batches) {
                            if (remainingToFulfill <= 0) break;

                            int take = Math.min(batch.getAvailableQuantity(), remainingToFulfill);
                            BigDecimal batchPrice = batch.getSellingPrice() != null && batch.getSellingPrice().compareTo(BigDecimal.ZERO) > 0
                                    ? batch.getSellingPrice()
                                    : (batch.getPurchasePrice() != null ? batch.getPurchasePrice() : BigDecimal.ZERO);
                            BigDecimal unitPrice = itemReq.getUnitPrice() != null && itemReq.getUnitPrice().compareTo(BigDecimal.ZERO) > 0
                                    ? itemReq.getUnitPrice()
                                    : batchPrice;

                            AllocatedItem alloc = new AllocatedItem();
                            alloc.medicineId = itemReq.getMedicineId();
                            alloc.batchId = batch.getUuid();
                            alloc.quantity = take;
                            alloc.unitPrice = unitPrice;
                            alloc.costPrice = batch.getPurchasePrice() != null ? batch.getPurchasePrice() : BigDecimal.ZERO;
                            alloc.totalPrice = unitPrice.multiply(BigDecimal.valueOf(take));

                            allocations.add(alloc);
                            remainingToFulfill -= take;
                        }

                        return Mono.just(allocations);
                    });
        }
    }

    private Mono<Void> saveIssueItemAndMovement(PatientMedicineIssueEntity issue, AllocatedItem alloc, UUID userId) {
        return batchRepository.deductStock(alloc.batchId, alloc.quantity)
                .flatMap(rowsUpdated -> {
                    if (rowsUpdated == 0) {
                        return Mono.error(new BadRequestException(MessageKeyConstants.INSUFFICIENT_STOCK));
                    }

                    PatientMedicineIssueItemEntity issueItem = new PatientMedicineIssueItemEntity();
                    issueItem.setIssueId(issue.getUuid());
                    issueItem.setMedicineId(alloc.medicineId);
                    issueItem.setBatchId(alloc.batchId);
                    issueItem.setQuantity(alloc.quantity);
                    issueItem.setUnitPrice(alloc.unitPrice);
                    issueItem.setCostPrice(alloc.costPrice);
                    issueItem.setTotalPrice(alloc.totalPrice);
                    issueItem.setActive(true);
                    issueItem.setIsDelete(false);
                    issueItem.setUserId(userId);
                    issueItem.setCreatedBy(userId);
                    issueItem.setModifiedBy(userId);
                    issueItem.setCreatedAt(LocalDateTime.now());
                    issueItem.setModifiedAt(LocalDateTime.now());

                    return issueItemRepository.save(issueItem)
                            .flatMap(savedItem -> batchRepository.findByUuidAndIsDeleteFalse(alloc.batchId)
                                    .flatMap(batch -> {
                                        MedicineStockMovementEntity movement = new MedicineStockMovementEntity();
                                        movement.setMedicineId(alloc.medicineId);
                                        movement.setBatchId(alloc.batchId);
                                        movement.setMovementType("PATIENT_ISSUE");
                                        movement.setQuantity(-alloc.quantity);
                                        movement.setBalanceAfter(batch.getAvailableQuantity());
                                        movement.setUnitPrice(alloc.unitPrice);
                                        movement.setReferenceId(issue.getUuid());
                                        movement.setReferenceType("PATIENT_ISSUE");
                                        movement.setReason("Issued to patient with issue # " + issue.getIssueNumber());
                                        movement.setActive(true);
                                        movement.setIsDelete(false);
                                        movement.setUserId(userId);
                                        movement.setCreatedBy(userId);
                                        movement.setModifiedBy(userId);
                                        movement.setCreatedAt(LocalDateTime.now());
                                        movement.setModifiedAt(LocalDateTime.now());

                                        Mono<MedicineStockMovementEntity> saveMove = movementRepository.save(movement);
                                        Mono<Integer> deductMed = medicineRepository.deductMedicineStock(alloc.medicineId, alloc.quantity);
                                        if (deductMed != null) {
                                            return saveMove.then(deductMed);
                                        }
                                        return saveMove;
                                    }));
                })
                .then();
    }

    private Mono<PatientMedicineIssueEntity> createInvoiceAndPayment(
            PatientEntity patient, PatientMedicineIssueEntity issue, BigDecimal subtotal, CreateMedicineIssueRequest request) {

        BigDecimal discount = request.getDiscount() != null ? request.getDiscount() : BigDecimal.ZERO;
        BigDecimal totalAmount = subtotal.subtract(discount);
        BigDecimal paidAmount = request.getPaidAmount() != null ? request.getPaidAmount() : BigDecimal.ZERO;

        String invoiceNumber = "INV-MED-" + issue.getIssueNumber();
        String status = paidAmount.compareTo(totalAmount) >= 0 ? "PAID" : (paidAmount.compareTo(BigDecimal.ZERO) > 0 ? "PARTIAL" : "PENDING");

        InvoiceEntity invoice = InvoiceEntity.builder()
                .patientId(patient.getUuid())
                .invoiceNumber(invoiceNumber)
                .issueDate(issue.getIssueDate())
                .dueDate(issue.getIssueDate())
                .subtotal(subtotal)
                .tax(BigDecimal.ZERO)
                .discount(discount)
                .totalAmount(totalAmount)
                .amountPaid(paidAmount)
                .status(status)
                .notes("Medicine Bill for Issue: " + issue.getIssueNumber())
                .build();

        invoice.setActive(true);
        invoice.setIsDelete(false);
        invoice.setUserId(request.getUserId());
        invoice.setCreatedBy(request.getUserId());
        invoice.setModifiedBy(request.getUserId());
        invoice.setCreatedAt(LocalDateTime.now());
        invoice.setModifiedAt(LocalDateTime.now());

        return invoiceRepository.save(invoice)
                .flatMap(savedInvoice -> {
                    issue.setInvoiceId(savedInvoice.getUuid());
                    issue.setModifiedAt(LocalDateTime.now());

                    Mono<Void> paymentMono = Mono.empty();
                    if (paidAmount.compareTo(BigDecimal.ZERO) > 0) {
                        PaymentEntity payment = PaymentEntity.builder()
                                .invoiceId(savedInvoice.getUuid())
                                .patientId(patient.getUuid())
                                .paymentDate(LocalDateTime.now())
                                .amount(paidAmount)
                                .paymentMethod(request.getPaymentMethod() != null ? request.getPaymentMethod() : "CASH")
                                .transactionId(request.getTransactionId())
                                .status("COMPLETED")
                                .notes("Payment on issue " + issue.getIssueNumber())
                                .build();

                        payment.setActive(true);
                        payment.setIsDelete(false);
                        payment.setUserId(request.getUserId());
                        payment.setCreatedBy(request.getUserId());
                        payment.setModifiedBy(request.getUserId());
                        payment.setCreatedAt(LocalDateTime.now());
                        payment.setModifiedAt(LocalDateTime.now());

                        paymentMono = paymentRepository.save(payment).then();
                    }

                    return paymentMono.then(issueRepository.save(issue));
                });
    }

    private String generateIssueNumber() {
        String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        int rand = ThreadLocalRandom.current().nextInt(1000, 9999);
        return "ISS-" + dateStr + "-" + rand;
    }

    @Override
    public Mono<ApiGetResponse> getIssueById(UUID id) {
        return medicineCustomRepository.getIssueByIdWithItems(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.ISSUE_NOT_FOUND)))
                .map(res -> {
                    ApiGetResponse apiResponse = new ApiGetResponse();
                    apiResponse.setResult(res);
                    return apiResponse;
                });
    }

    @Override
    public Mono<ApiGetResponse> getIssuesByPatient(UUID patientId) {
        return medicineCustomRepository.getIssuesByPatientWithItems(patientId)
                .collectList()
                .map(list -> {
                    ApiGetResponse res = new ApiGetResponse();
                    res.setResult(list);
                    res.setTotalElements((long) list.size());
                    res.setNoOfElements(list.size());
                    res.setNoOfPages(list.isEmpty() ? 0 : 1);
                    return res;
                });
    }

    @Override
    public Mono<ApiGetResponse> getAllIssues(UUID patientId, LocalDate startDate, LocalDate endDate, int page, int size) {
        int limit = size > 0 ? size : 10;
        long offset = (long) Math.max(page, 0) * limit;

        return medicineCustomRepository.getIssuesWithItems(patientId, startDate, endDate, limit, offset)
                .collectList()
                .zipWith(issueRepository.countSearchIssues(patientId, startDate, endDate))
                .map(tuple -> {
                    List<MedicineIssueResponse> list = tuple.getT1();
                    Long total = tuple.getT2();

                    ApiGetResponse res = new ApiGetResponse();
                    res.setResult(list);
                    res.setTotalElements(total);
                    res.setNoOfElements(list.size());
                    res.setNoOfPages((int) Math.ceil((double) total / limit));
                    return res;
                });
    }
}
