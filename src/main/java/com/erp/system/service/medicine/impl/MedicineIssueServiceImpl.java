package com.erp.system.service.medicine.impl;

import com.erp.system.constants.MessageKeyConstants;
import com.erp.system.exception.BadRequestException;
import com.erp.system.exception.ResourceNotFoundException;
import com.erp.system.payload.request.CreateMedicineIssueRequest;
import com.erp.system.payload.request.MedicineIssueItemRequest;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import com.erp.system.payload.response.MedicineIssueResponse;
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

                    // Step 1: Allocate items either by explicit batch or FIFO
                    return Flux.fromIterable(request.getItems())
                            .concatMap(itemReq -> allocateItem(itemReq, issueDate))
                            .collectList()
                            .flatMap(allocatedItemsList -> {
                                if (allocatedItemsList.isEmpty()) {
                                    return Mono.error(new BadRequestException(MessageKeyConstants.ITEMS_ARE_REQUIRED));
                                }

                                // Flatten the list of allocations (since 1 requested item could split across multiple FIFO batches)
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
                                        .flatMap(savedIssue -> {
                                            // Step 2: Save issue items, deduct batch stock, and record stock movements
                                            return Flux.fromIterable(allAllocations)
                                                    .concatMap(alloc -> saveIssueItemAndMovement(savedIssue, alloc, request.getUserId()))
                                                    .then(Mono.defer(() -> {
                                                        // Step 3: Billing integration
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
                                                    });
                                        });
                            });
                });
    }

    private Mono<List<AllocatedItem>> allocateItem(MedicineIssueItemRequest itemReq, LocalDate issueDate) {
        if (itemReq.getBatchId() != null) {
            // Explicit batch allocation
            return batchRepository.findByUuidAndIsDeleteFalse(itemReq.getBatchId())
                    .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.BATCH_NOT_FOUND)))
                    .flatMap(batch -> {
                        if (batch.getExpiryDate() != null && batch.getExpiryDate().isBefore(issueDate)) {
                            return Mono.error(new BadRequestException(MessageKeyConstants.BATCH_EXPIRED));
                        }
                        if (batch.getAvailableQuantity() < itemReq.getQuantity()) {
                            return Mono.error(new BadRequestException(MessageKeyConstants.INSUFFICIENT_STOCK));
                        }

                        BigDecimal unitPrice = itemReq.getUnitPrice() != null && itemReq.getUnitPrice().compareTo(BigDecimal.ZERO) > 0
                                ? itemReq.getUnitPrice()
                                : (batch.getSellingPrice() != null ? batch.getSellingPrice() : BigDecimal.ZERO);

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
            // FIFO allocation
            return batchRepository.findByMedicineIdAndActiveTrueAndIsDeleteFalseAndAvailableQuantityGreaterThanOrderByExpiryDateAsc(
                            itemReq.getMedicineId(), 0)
                    .filter(b -> b.getExpiryDate() == null || !b.getExpiryDate().isBefore(issueDate))
                    .collectList()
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
                            BigDecimal unitPrice = itemReq.getUnitPrice() != null && itemReq.getUnitPrice().compareTo(BigDecimal.ZERO) > 0
                                    ? itemReq.getUnitPrice()
                                    : (batch.getSellingPrice() != null ? batch.getSellingPrice() : BigDecimal.ZERO);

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
        // Atomic deduction from batch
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

                                        return movementRepository.save(movement);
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
        return issueRepository.findByUuidAndIsDeleteFalse(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.ISSUE_NOT_FOUND)))
                .flatMap(this::mapToIssueResponse)
                .map(res -> {
                    ApiGetResponse apiResponse = new ApiGetResponse();
                    apiResponse.setResult(res);
                    return apiResponse;
                });
    }

    @Override
    public Mono<ApiGetResponse> getIssuesByPatient(UUID patientId) {
        return issueRepository.findByPatientIdAndIsDeleteFalseOrderByIssueDateDesc(patientId)
                .flatMap(this::mapToIssueResponse)
                .collectList()
                .map(list -> {
                    ApiGetResponse res = new ApiGetResponse();
                    res.setResult(list);
                    res.setTotalElements((long) list.size());
                    res.setNoOfElements(list.size());
                    res.setNoOfPages(1);
                    return res;
                });
    }

    @Override
    public Mono<ApiGetResponse> getAllIssues(UUID patientId, LocalDate startDate, LocalDate endDate, int page, int size) {
        int limit = size > 0 ? size : 10;
        long offset = (long) Math.max(page, 0) * limit;

        return issueRepository.searchIssues(patientId, startDate, endDate, limit, offset)
                .flatMap(this::mapToIssueResponse)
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

    private Mono<MedicineIssueResponse> mapToIssueResponse(PatientMedicineIssueEntity issue) {
        Mono<String> patientNameMono = patientRepository.findById(issue.getPatientId())
                .map(PatientEntity::getName)
                .defaultIfEmpty("Unknown");

        Mono<String> invoiceNumberMono = issue.getInvoiceId() != null
                ? invoiceRepository.findById(issue.getInvoiceId())
                .map(InvoiceEntity::getInvoiceNumber)
                .defaultIfEmpty("-")
                : Mono.just("-");

        Mono<List<MedicineIssueResponse.IssueItemDetail>> itemsMono = issueItemRepository.findByIssueIdAndIsDeleteFalse(issue.getUuid())
                .flatMap(item -> Mono.zip(
                        medicineRepository.findByUuidAndIsDeleteFalse(item.getMedicineId())
                                .map(MedicineEntity::getMedicineName)
                                .defaultIfEmpty("Unknown"),
                        batchRepository.findByUuidAndIsDeleteFalse(item.getBatchId())
                                .map(MedicineBatchEntity::getBatchNumber)
                                .defaultIfEmpty("-")
                ).map(tuple -> MedicineIssueResponse.IssueItemDetail.builder()
                        .uuid(item.getUuid())
                        .medicineId(item.getMedicineId())
                        .medicineName(tuple.getT1())
                        .batchId(item.getBatchId())
                        .batchNumber(tuple.getT2())
                        .quantity(item.getQuantity())
                        .unitPrice(item.getUnitPrice())
                        .costPrice(item.getCostPrice())
                        .totalPrice(item.getTotalPrice())
                        .build()))
                .collectList();

        return Mono.zip(patientNameMono, invoiceNumberMono, itemsMono)
                .map(tuple -> MedicineIssueResponse.builder()
                        .uuid(issue.getUuid())
                        .issueNumber(issue.getIssueNumber())
                        .patientId(issue.getPatientId())
                        .patientName(tuple.getT1())
                        .consultationId(issue.getConsultationId())
                        .invoiceId(issue.getInvoiceId())
                        .invoiceNumber(tuple.getT2())
                        .issueDate(issue.getIssueDate())
                        .totalAmount(issue.getTotalAmount())
                        .totalCogs(issue.getTotalCogs())
                        .status(issue.getStatus())
                        .notes(issue.getNotes())
                        .items(tuple.getT3())
                        .createdAt(issue.getCreatedAt())
                        .build());
    }
}

