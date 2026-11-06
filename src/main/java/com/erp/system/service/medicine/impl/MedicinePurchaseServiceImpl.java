package com.erp.system.service.medicine.impl;

import com.erp.system.constants.MessageKeyConstants;
import com.erp.system.exception.DuplicateResourceException;
import com.erp.system.exception.ResourceNotFoundException;
import com.erp.system.payload.request.CreateMedicinePurchaseRequest;
import com.erp.system.payload.request.MedicinePurchaseItemRequest;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import com.erp.system.payload.response.MedicinePurchaseResponse;
import com.erp.system.persistence.entity.MedicineBatchEntity;
import com.erp.system.persistence.entity.MedicineEntity;
import com.erp.system.persistence.entity.MedicinePurchaseEntity;
import com.erp.system.persistence.entity.MedicinePurchaseItemEntity;
import com.erp.system.persistence.entity.MedicineStockMovementEntity;
import com.erp.system.persistence.repository.*;
import com.erp.system.service.medicine.MedicinePurchaseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class MedicinePurchaseServiceImpl implements MedicinePurchaseService {

    private final MedicinePurchaseRepository purchaseRepository;
    private final MedicinePurchaseItemRepository purchaseItemRepository;
    private final MedicineRepository medicineRepository;
    private final MedicineBatchRepository batchRepository;
    private final MedicineStockMovementRepository movementRepository;

    @Override
    @Transactional
    public Mono<ApiResponse> createPurchase(CreateMedicinePurchaseRequest request) {
        String invNumber = request.getInvoiceNumber().trim();

        return purchaseRepository.existsByInvoiceNumberIgnoreCaseAndIsDeleteFalse(invNumber)
                .flatMap(exists -> {
                    if (Boolean.TRUE.equals(exists)) {
                        return Mono.error(new DuplicateResourceException(MessageKeyConstants.PURCHASE_INVOICE_ALREADY_EXISTS));
                    }

                    BigDecimal subtotal = BigDecimal.ZERO;
                    for (MedicinePurchaseItemRequest item : request.getItems()) {
                        BigDecimal itemTotal = item.getPurchasePrice().multiply(BigDecimal.valueOf(item.getQuantity()));
                        subtotal = subtotal.add(itemTotal);
                    }

                    BigDecimal tax = request.getTax() != null ? request.getTax() : BigDecimal.ZERO;
                    BigDecimal discount = request.getDiscount() != null ? request.getDiscount() : BigDecimal.ZERO;
                    BigDecimal total = subtotal.add(tax).subtract(discount);

                    MedicinePurchaseEntity purchase = new MedicinePurchaseEntity();
                    purchase.setSupplierName(request.getSupplierName() != null ? request.getSupplierName().trim() : null);
                    purchase.setInvoiceNumber(invNumber);
                    purchase.setPurchaseDate(request.getPurchaseDate());
                    purchase.setSubtotal(subtotal);
                    purchase.setTax(tax);
                    purchase.setDiscount(discount);
                    purchase.setTotalAmount(total);
                    purchase.setPaymentStatus(request.getPaymentStatus() != null ? request.getPaymentStatus() : "PAID");
                    purchase.setNotes(request.getNotes());
                    purchase.setActive(true);
                    purchase.setIsDelete(false);
                    purchase.setUserId(request.getUserId());
                    purchase.setCreatedBy(request.getUserId());
                    purchase.setModifiedBy(request.getUserId());
                    purchase.setCreatedAt(LocalDateTime.now());
                    purchase.setModifiedAt(LocalDateTime.now());

                    return purchaseRepository.save(purchase)
                            .flatMap(savedPurchase -> Flux.fromIterable(request.getItems())
                                    .concatMap(item -> processPurchaseItem(savedPurchase, item, request.getUserId()))
                                    .then(Mono.defer(() -> {
                                        ApiResponse res = new ApiResponse();
                                        res.setStatus(true);
                                        res.setMessage("Medicine purchase created successfully with inventory updated");
                                        return Mono.just(res);
                                    })));
                });
    }

    private Mono<Void> processPurchaseItem(MedicinePurchaseEntity purchase, MedicinePurchaseItemRequest item, UUID userId) {
        BigDecimal itemTotal = item.getPurchasePrice().multiply(BigDecimal.valueOf(item.getQuantity()));

        MedicinePurchaseItemEntity purchaseItem = new MedicinePurchaseItemEntity();
        purchaseItem.setPurchaseId(purchase.getUuid());
        purchaseItem.setMedicineId(item.getMedicineId());
        purchaseItem.setBatchNumber(item.getBatchNumber().trim());
        purchaseItem.setExpiryDate(item.getExpiryDate());
        purchaseItem.setManufacturingDate(item.getManufacturingDate());
        purchaseItem.setQuantity(item.getQuantity());
        purchaseItem.setPurchasePrice(item.getPurchasePrice());
        purchaseItem.setSellingPrice(item.getSellingPrice() != null ? item.getSellingPrice() : BigDecimal.ZERO);
        purchaseItem.setTotalAmount(itemTotal);
        purchaseItem.setActive(true);
        purchaseItem.setIsDelete(false);
        purchaseItem.setUserId(userId);
        purchaseItem.setCreatedBy(userId);
        purchaseItem.setModifiedBy(userId);
        purchaseItem.setCreatedAt(LocalDateTime.now());
        purchaseItem.setModifiedAt(LocalDateTime.now());

        return purchaseItemRepository.save(purchaseItem)
                .flatMap(savedItem -> batchRepository.findByMedicineIdAndBatchNumberIgnoreCaseAndIsDeleteFalse(
                                item.getMedicineId(), item.getBatchNumber().trim())
                        .flatMap(existingBatch -> {
                            int newAvail = existingBatch.getAvailableQuantity() + item.getQuantity();
                            existingBatch.setAvailableQuantity(newAvail);
                            existingBatch.setInitialQuantity(existingBatch.getInitialQuantity() + item.getQuantity());
                            existingBatch.setPurchasePrice(item.getPurchasePrice());
                            if (item.getSellingPrice() != null && item.getSellingPrice().compareTo(BigDecimal.ZERO) > 0) {
                                existingBatch.setSellingPrice(item.getSellingPrice());
                            }
                            existingBatch.setModifiedAt(LocalDateTime.now());
                            existingBatch.setModifiedBy(userId);

                            return batchRepository.save(existingBatch)
                                    .flatMap(updatedBatch -> recordMovement(purchase, item, updatedBatch.getUuid(), newAvail, userId));
                        })
                        .switchIfEmpty(Mono.defer(() -> {
                            MedicineBatchEntity newBatch = new MedicineBatchEntity();
                            newBatch.setMedicineId(item.getMedicineId());
                            newBatch.setBatchNumber(item.getBatchNumber().trim());
                            newBatch.setExpiryDate(item.getExpiryDate());
                            newBatch.setManufacturingDate(item.getManufacturingDate());
                            newBatch.setPurchasePrice(item.getPurchasePrice());
                            newBatch.setSellingPrice(item.getSellingPrice() != null ? item.getSellingPrice() : BigDecimal.ZERO);
                            newBatch.setInitialQuantity(item.getQuantity());
                            newBatch.setAvailableQuantity(item.getQuantity());
                            newBatch.setSupplierName(purchase.getSupplierName());
                            newBatch.setPurchaseReference(purchase.getInvoiceNumber());
                            newBatch.setActive(true);
                            newBatch.setIsDelete(false);
                            newBatch.setUserId(userId);
                            newBatch.setCreatedBy(userId);
                            newBatch.setModifiedBy(userId);
                            newBatch.setCreatedAt(LocalDateTime.now());
                            newBatch.setModifiedAt(LocalDateTime.now());

                            return batchRepository.save(newBatch)
                                    .flatMap(savedBatch -> recordMovement(purchase, item, savedBatch.getUuid(), item.getQuantity(), userId));
                        }))
                ).then();
    }

    private Mono<Void> recordMovement(MedicinePurchaseEntity purchase, MedicinePurchaseItemRequest item, UUID batchId, int balanceAfter, UUID userId) {
        MedicineStockMovementEntity movement = new MedicineStockMovementEntity();
        movement.setMedicineId(item.getMedicineId());
        movement.setBatchId(batchId);
        movement.setMovementType("PURCHASE");
        movement.setQuantity(item.getQuantity());
        movement.setBalanceAfter(balanceAfter);
        movement.setUnitPrice(item.getPurchasePrice());
        movement.setReferenceId(purchase.getUuid());
        movement.setReferenceType("PURCHASE");
        movement.setReason("Purchase Invoice " + purchase.getInvoiceNumber());
        movement.setActive(true);
        movement.setIsDelete(false);
        movement.setUserId(userId);
        movement.setCreatedBy(userId);
        movement.setModifiedBy(userId);
        movement.setCreatedAt(LocalDateTime.now());
        movement.setModifiedAt(LocalDateTime.now());

        return movementRepository.save(movement)
                .flatMap(m -> medicineRepository.findByUuidAndIsDeleteFalse(item.getMedicineId())
                        .flatMap(med -> {
                            med.setPurchasePrice(item.getPurchasePrice());
                            if (item.getSellingPrice() != null && item.getSellingPrice().compareTo(BigDecimal.ZERO) > 0) {
                                med.setSellingPrice(item.getSellingPrice());
                            }
                            med.setModifiedAt(LocalDateTime.now());
                            return medicineRepository.save(med);
                        }))
                .then();
    }

    @Override
    public Mono<ApiGetResponse> getPurchaseById(UUID id) {
        return purchaseRepository.findByUuidAndIsDeleteFalse(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.PURCHASE_NOT_FOUND)))
                .flatMap(purchase -> purchaseItemRepository.findByPurchaseIdAndIsDeleteFalse(purchase.getUuid())
                        .flatMap(item -> medicineRepository.findByUuidAndIsDeleteFalse(item.getMedicineId())
                                .map(MedicineEntity::getMedicineName)
                                .defaultIfEmpty("Unknown")
                                .map(name -> MedicinePurchaseResponse.PurchaseItemDetail.builder()
                                        .uuid(item.getUuid())
                                        .medicineId(item.getMedicineId())
                                        .medicineName(name)
                                        .batchNumber(item.getBatchNumber())
                                        .expiryDate(item.getExpiryDate())
                                        .manufacturingDate(item.getManufacturingDate())
                                        .quantity(item.getQuantity())
                                        .purchasePrice(item.getPurchasePrice())
                                        .sellingPrice(item.getSellingPrice())
                                        .totalAmount(item.getTotalAmount())
                                        .build()))
                        .collectList()
                        .map(items -> {
                            MedicinePurchaseResponse res = MedicinePurchaseResponse.builder()
                                    .uuid(purchase.getUuid())
                                    .supplierName(purchase.getSupplierName())
                                    .invoiceNumber(purchase.getInvoiceNumber())
                                    .purchaseDate(purchase.getPurchaseDate())
                                    .subtotal(purchase.getSubtotal())
                                    .tax(purchase.getTax())
                                    .discount(purchase.getDiscount())
                                    .totalAmount(purchase.getTotalAmount())
                                    .paymentStatus(purchase.getPaymentStatus())
                                    .notes(purchase.getNotes())
                                    .items(items)
                                    .createdAt(purchase.getCreatedAt())
                                    .build();

                            ApiGetResponse apiResponse = new ApiGetResponse();
                            apiResponse.setResult(res);
                            return apiResponse;
                        }));
    }

    @Override
    public Mono<ApiGetResponse> getAllPurchases(String search, LocalDate startDate, LocalDate endDate, int page, int size) {
        int limit = size > 0 ? size : 10;
        long offset = (long) Math.max(page, 0) * limit;

        return purchaseRepository.searchPurchases(search, startDate, endDate, limit, offset)
                .flatMap(purchase -> purchaseItemRepository.findByPurchaseIdAndIsDeleteFalse(purchase.getUuid())
                        .flatMap(item -> medicineRepository.findByUuidAndIsDeleteFalse(item.getMedicineId())
                                .map(MedicineEntity::getMedicineName)
                                .defaultIfEmpty("Unknown")
                                .map(name -> MedicinePurchaseResponse.PurchaseItemDetail.builder()
                                        .uuid(item.getUuid())
                                        .medicineId(item.getMedicineId())
                                        .medicineName(name)
                                        .batchNumber(item.getBatchNumber())
                                        .expiryDate(item.getExpiryDate())
                                        .manufacturingDate(item.getManufacturingDate())
                                        .quantity(item.getQuantity())
                                        .purchasePrice(item.getPurchasePrice())
                                        .sellingPrice(item.getSellingPrice())
                                        .totalAmount(item.getTotalAmount())
                                        .build()))
                        .collectList()
                        .map(items -> MedicinePurchaseResponse.builder()
                                .uuid(purchase.getUuid())
                                .supplierName(purchase.getSupplierName())
                                .invoiceNumber(purchase.getInvoiceNumber())
                                .purchaseDate(purchase.getPurchaseDate())
                                .subtotal(purchase.getSubtotal())
                                .tax(purchase.getTax())
                                .discount(purchase.getDiscount())
                                .totalAmount(purchase.getTotalAmount())
                                .paymentStatus(purchase.getPaymentStatus())
                                .notes(purchase.getNotes())
                                .items(items)
                                .createdAt(purchase.getCreatedAt())
                                .build()))
                .collectList()
                .zipWith(purchaseRepository.countSearchPurchases(search, startDate, endDate))
                .map(tuple -> {
                    List<MedicinePurchaseResponse> list = tuple.getT1();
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

