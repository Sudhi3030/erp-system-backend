package com.erp.system.service.medicine.impl;

import com.erp.system.constants.MessageKeyConstants;
import com.erp.system.exception.DuplicateResourceException;
import com.erp.system.exception.ResourceNotFoundException;
import com.erp.system.payload.request.CreateMedicineRequest;
import com.erp.system.payload.request.UpdateMedicineRequest;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import com.erp.system.payload.response.MedicineResponse;
import com.erp.system.persistence.custom.repository.MedicineCustomRepository;
import com.erp.system.persistence.entity.MedicineBatchEntity;
import com.erp.system.persistence.entity.MedicineEntity;
import com.erp.system.persistence.repository.MedicineBatchRepository;
import com.erp.system.persistence.repository.MedicinePurchaseItemRepository;
import com.erp.system.persistence.repository.MedicineRepository;
import com.erp.system.persistence.repository.PatientMedicineIssueItemRepository;
import com.erp.system.service.medicine.MedicineService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class MedicineServiceImpl implements MedicineService {

    private final MedicineRepository medicineRepository;
    private final MedicineCustomRepository medicineCustomRepository;
    private final MedicineBatchRepository medicineBatchRepository;
    private final MedicinePurchaseItemRepository purchaseItemRepository;
    private final PatientMedicineIssueItemRepository issueItemRepository;

    @Override
    @Transactional
    public Mono<ApiResponse> createMedicine(CreateMedicineRequest request) {
        String name = request.getMedicineName().trim();
        return medicineRepository.existsByMedicineNameIgnoreCaseAndIsDeleteFalse(name)
                .flatMap(exists -> {
                    if (Boolean.TRUE.equals(exists)) {
                        return Mono.error(new DuplicateResourceException(MessageKeyConstants.MEDICINE_ALREADY_EXISTS));
                    }

                    Integer explicitStock = request.getTotalQuantity() != null ? request.getTotalQuantity()
                            : (request.getQuantity() != null ? request.getQuantity()
                            : (request.getTotalStock() != null ? request.getTotalStock()
                            : (request.getTotalStocks() != null ? request.getTotalStocks()
                            : (request.getStock() != null ? request.getStock()
                            : (request.getAvailableStock() != null ? request.getAvailableStock()
                            : request.getInitialStock())))));
                    Integer maxStock = request.getMaxStock() != null ? request.getMaxStock()
                            : (explicitStock != null ? explicitStock : 0);
                    Integer initialStock = explicitStock != null ? explicitStock : maxStock;

                    BigDecimal basePrice = request.getPrice() != null ? request.getPrice()
                            : (request.getSellingPrice() != null ? request.getSellingPrice()
                            : (request.getPurchasePrice() != null ? request.getPurchasePrice() : BigDecimal.ZERO));
                    BigDecimal purchasePrice = request.getPurchasePrice() != null ? request.getPurchasePrice() : basePrice;
                    BigDecimal sellingPrice = request.getSellingPrice() != null ? request.getSellingPrice() : basePrice;
                    Integer minStock = request.getMinStock() != null ? request.getMinStock()
                            : (request.getMinimumStockLevel() != null ? request.getMinimumStockLevel() : 10);

                    MedicineEntity entity = new MedicineEntity();
                    entity.setMedicineName(name);
                    entity.setGenericName(request.getGenericName() != null ? request.getGenericName().trim() : null);
                    entity.setCategory(request.getCategory() != null ? request.getCategory().trim() : null);
                    entity.setBrandName(request.getBrandName() != null ? request.getBrandName().trim() : null);
                    entity.setManufacturer(request.getManufacturer() != null ? request.getManufacturer().trim() : null);
                    entity.setDescription(request.getDescription());
                    entity.setUnit(request.getUnit().trim());
                    entity.setPurchasePrice(purchasePrice);
                    entity.setSellingPrice(sellingPrice);
                    entity.setMinimumStockLevel(minStock);
                    entity.setMaxStock(maxStock);
                    entity.setStock(initialStock);
                    entity.setTotalStock(initialStock);
                    entity.setActive(true);
                    entity.setIsDelete(false);
                    entity.setUserId(request.getUserId());
                    entity.setCreatedBy(request.getUserId());
                    entity.setModifiedBy(request.getUserId());
                    entity.setCreatedAt(LocalDateTime.now());
                    entity.setModifiedAt(LocalDateTime.now());

                    return medicineRepository.save(entity)
                            .flatMap(saved -> {
                                if (initialStock != null && initialStock > 0 && saved.getUuid() != null) {
                                    MedicineBatchEntity initialBatch = new MedicineBatchEntity();
                                    initialBatch.setMedicineId(saved.getUuid());
                                    initialBatch.setBatchNumber("BATCH-INIT-" + saved.getUuid().toString().substring(0, 8).toUpperCase());
                                    initialBatch.setExpiryDate(LocalDate.now().plusYears(2));
                                    initialBatch.setManufacturingDate(LocalDate.now());
                                    initialBatch.setPurchasePrice(saved.getPurchasePrice() != null ? saved.getPurchasePrice() : BigDecimal.ZERO);
                                    initialBatch.setSellingPrice(saved.getSellingPrice() != null ? saved.getSellingPrice() : BigDecimal.ZERO);
                                    initialBatch.setInitialQuantity(initialStock);
                                    initialBatch.setAvailableQuantity(initialStock);
                                    initialBatch.setPurchaseReference("INITIAL_CATALOG_STOCK");
                                    initialBatch.setActive(true);
                                    initialBatch.setIsDelete(false);
                                    initialBatch.setUserId(request.getUserId());
                                    initialBatch.setCreatedBy(request.getUserId());
                                    initialBatch.setModifiedBy(request.getUserId());
                                    initialBatch.setCreatedAt(LocalDateTime.now());
                                    initialBatch.setModifiedAt(LocalDateTime.now());

                                    Mono<MedicineBatchEntity> batchSave = medicineBatchRepository.save(initialBatch);
                                    if (batchSave != null) {
                                        return batchSave.thenReturn(saved);
                                    }
                                }
                                return Mono.just(saved);
                            })
                            .map(saved -> {
                                ApiResponse res = new ApiResponse();
                                res.setStatus(true);
                                res.setMessage("Medicine created successfully");
                                return res;
                            });
                });
    }

    @Override
    @Transactional
    public Mono<ApiResponse> updateMedicine(UpdateMedicineRequest request) {
        return medicineRepository.findByUuidAndIsDeleteFalse(request.getUuid())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.MEDICINE_NOT_FOUND)))
                .flatMap(entity -> {
                    Mono<Boolean> duplicateCheck = Mono.just(false);
                    if (request.getMedicineName() != null && !request.getMedicineName().trim().equalsIgnoreCase(entity.getMedicineName())) {
                        duplicateCheck = medicineRepository.existsByMedicineNameIgnoreCaseAndUuidNotAndIsDeleteFalse(
                                request.getMedicineName().trim(), entity.getUuid());
                    }

                    return duplicateCheck.flatMap(exists -> {
                        if (Boolean.TRUE.equals(exists)) {
                            return Mono.error(new DuplicateResourceException(MessageKeyConstants.MEDICINE_ALREADY_EXISTS));
                        }

                        if (request.getMedicineName() != null && !request.getMedicineName().trim().isEmpty()) {
                            entity.setMedicineName(request.getMedicineName().trim());
                        }
                        if (request.getGenericName() != null) {
                            entity.setGenericName(request.getGenericName().trim());
                        }
                        if (request.getCategory() != null) {
                            entity.setCategory(request.getCategory().trim());
                        }
                        if (request.getBrandName() != null) {
                            entity.setBrandName(request.getBrandName().trim());
                        }
                        if (request.getManufacturer() != null) {
                            entity.setManufacturer(request.getManufacturer().trim());
                        }
                        if (request.getDescription() != null) {
                            entity.setDescription(request.getDescription());
                        }
                        if (request.getUnit() != null && !request.getUnit().trim().isEmpty()) {
                            entity.setUnit(request.getUnit().trim());
                        }
                        if (request.getPrice() != null) {
                            entity.setPurchasePrice(request.getPurchasePrice() != null ? request.getPurchasePrice() : request.getPrice());
                            entity.setSellingPrice(request.getSellingPrice() != null ? request.getSellingPrice() : request.getPrice());
                        } else {
                            if (request.getPurchasePrice() != null) {
                                entity.setPurchasePrice(request.getPurchasePrice());
                                if (request.getSellingPrice() == null) {
                                    entity.setSellingPrice(request.getPurchasePrice());
                                }
                            }
                            if (request.getSellingPrice() != null) {
                                entity.setSellingPrice(request.getSellingPrice());
                            }
                        }
                        Integer updatedMinStock = request.getMinStock() != null ? request.getMinStock() : request.getMinimumStockLevel();
                        if (updatedMinStock != null) {
                            entity.setMinimumStockLevel(updatedMinStock);
                        }
                        Integer explicitUpdatedStock = request.getTotalQuantity() != null ? request.getTotalQuantity()
                                : (request.getQuantity() != null ? request.getQuantity()
                                : (request.getTotalStock() != null ? request.getTotalStock()
                                : (request.getTotalStocks() != null ? request.getTotalStocks()
                                : (request.getStock() != null ? request.getStock()
                                : (request.getAvailableStock() != null ? request.getAvailableStock() : request.getInitialStock())))));
                        if (request.getMaxStock() != null) {
                            entity.setMaxStock(request.getMaxStock());
                        } else if (explicitUpdatedStock != null && (entity.getMaxStock() == null || entity.getMaxStock() == 0)) {
                            entity.setMaxStock(explicitUpdatedStock);
                        }
                        Integer updatedStock = explicitUpdatedStock != null ? explicitUpdatedStock : request.getMaxStock();
                        if (updatedStock != null) {
                            entity.setStock(updatedStock);
                            entity.setTotalStock(updatedStock);
                        }
                        if (request.getActive() != null) {
                            entity.setActive(request.getActive());
                        }

                        entity.setModifiedBy(request.getUserId());
                        entity.setModifiedAt(LocalDateTime.now());

                        return medicineRepository.save(entity)
                                .flatMap(updated -> {
                                    if (updatedStock != null && updated.getUuid() != null) {
                                        var batchesFlux = medicineBatchRepository.findByMedicineIdAndIsDeleteFalseOrderByExpiryDateAsc(updated.getUuid());
                                        if (batchesFlux != null) {
                                            return batchesFlux.collectList()
                                                    .flatMap(batches -> {
                                                        if (batches.isEmpty() && updatedStock > 0) {
                                                            MedicineBatchEntity initialBatch = new MedicineBatchEntity();
                                                            initialBatch.setMedicineId(updated.getUuid());
                                                            initialBatch.setBatchNumber("BATCH-INIT-" + updated.getUuid().toString().substring(0, 8).toUpperCase());
                                                            initialBatch.setExpiryDate(LocalDate.now().plusYears(2));
                                                            initialBatch.setManufacturingDate(LocalDate.now());
                                                            initialBatch.setPurchasePrice(updated.getPurchasePrice() != null ? updated.getPurchasePrice() : BigDecimal.ZERO);
                                                            initialBatch.setSellingPrice(updated.getSellingPrice() != null ? updated.getSellingPrice() : BigDecimal.ZERO);
                                                            initialBatch.setInitialQuantity(updatedStock);
                                                            initialBatch.setAvailableQuantity(updatedStock);
                                                            initialBatch.setPurchaseReference("CATALOG_STOCK_UPDATE");
                                                            initialBatch.setActive(true);
                                                            initialBatch.setIsDelete(false);
                                                            initialBatch.setUserId(request.getUserId());
                                                            initialBatch.setCreatedBy(request.getUserId());
                                                            initialBatch.setModifiedBy(request.getUserId());
                                                            initialBatch.setCreatedAt(LocalDateTime.now());
                                                            initialBatch.setModifiedAt(LocalDateTime.now());
                                                            Mono<MedicineBatchEntity> saveBatch = medicineBatchRepository.save(initialBatch);
                                                            return saveBatch != null ? saveBatch.thenReturn(updated) : Mono.just(updated);
                                                        } else if (!batches.isEmpty()) {
                                                            int currentTotal = batches.stream()
                                                                    .mapToInt(b -> b.getAvailableQuantity() != null ? b.getAvailableQuantity() : 0)
                                                                    .sum();
                                                            int diff = updatedStock - currentTotal;
                                                            if (diff > 0) {
                                                                MedicineBatchEntity targetBatch = batches.get(batches.size() - 1);
                                                                int newBatchQty = (targetBatch.getAvailableQuantity() != null ? targetBatch.getAvailableQuantity() : 0) + diff;
                                                                targetBatch.setAvailableQuantity(newBatchQty);
                                                                targetBatch.setModifiedAt(LocalDateTime.now());
                                                                Mono<MedicineBatchEntity> saveBatch = medicineBatchRepository.save(targetBatch);
                                                                return saveBatch != null ? saveBatch.thenReturn(updated) : Mono.just(updated);
                                                            } else if (diff < 0) {
                                                                int remainingToDeduct = Math.abs(diff);
                                                                List<Mono<MedicineBatchEntity>> updates = new ArrayList<>();
                                                                for (int i = batches.size() - 1; i >= 0 && remainingToDeduct > 0; i--) {
                                                                    MedicineBatchEntity b = batches.get(i);
                                                                    int avail = b.getAvailableQuantity() != null ? b.getAvailableQuantity() : 0;
                                                                    if (avail <= 0) continue;
                                                                    int deduct = Math.min(avail, remainingToDeduct);
                                                                    b.setAvailableQuantity(avail - deduct);
                                                                    b.setModifiedAt(LocalDateTime.now());
                                                                    Mono<MedicineBatchEntity> saveB = medicineBatchRepository.save(b);
                                                                    if (saveB != null) {
                                                                        updates.add(saveB);
                                                                    }
                                                                    remainingToDeduct -= deduct;
                                                                }
                                                                return reactor.core.publisher.Flux.concat(updates).then(Mono.just(updated));
                                                            }
                                                        }
                                                        return Mono.just(updated);
                                                    });
                                        }
                                    }
                                    return Mono.just(updated);
                                })
                                .map(updated -> {
                                    ApiResponse res = new ApiResponse();
                                    res.setStatus(true);
                                    res.setMessage("Medicine updated successfully");
                                    return res;
                                });
                    });
                });
    }

    @Override
    public Mono<ApiGetResponse> getMedicineById(UUID id) {
        return medicineCustomRepository.getMedicineByIdWithStock(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.MEDICINE_NOT_FOUND)))
                .map(response -> {
                    ApiGetResponse res = new ApiGetResponse();
                    res.setResult(response);
                    return res;
                });
    }

    @Override
    public Mono<ApiGetResponse> getAllMedicines(String search, Boolean active, int page, int size) {
        int limit = size > 0 ? size : 10;
        long offset = (long) Math.max(page, 0) * limit;

        return medicineCustomRepository.getMedicinesWithStock(search, active, limit, offset)
                .collectList()
                .zipWith(medicineRepository.countSearchMedicines(search, active))
                .map(tuple -> {
                    List<MedicineResponse> list = tuple.getT1();
                    Long total = tuple.getT2();

                    ApiGetResponse res = new ApiGetResponse();
                    res.setResult(list);
                    res.setTotalElements(total);
                    res.setNoOfElements(list.size());
                    res.setNoOfPages((int) Math.ceil((double) total / limit));
                    return res;
                });
    }

    @Override
    public Mono<ApiGetResponse> getAllActiveMedicines() {
        return medicineCustomRepository.getMedicinesWithStock(null, true, 0, 0)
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
    @Transactional
    public Mono<ApiResponse> deleteMedicine(UUID id) {
        return medicineRepository.findByUuidAndIsDeleteFalse(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.MEDICINE_NOT_FOUND)))
                .flatMap(medicine -> {
                    Mono<Boolean> hasBatches = medicineBatchRepository.existsByMedicineIdAndIsDeleteFalse(id);
                    Mono<Boolean> hasPurchases = purchaseItemRepository.existsByMedicineIdAndIsDeleteFalse(id);
                    Mono<Boolean> hasIssues = issueItemRepository.existsByMedicineIdAndIsDeleteFalse(id);

                    return Mono.zip(hasBatches, hasPurchases, hasIssues)
                            .flatMap(tuple -> {
                                boolean hasTransactions = tuple.getT1() || tuple.getT2() || tuple.getT3();
                                if (hasTransactions) {
                                    medicine.setActive(false);
                                    medicine.setModifiedAt(LocalDateTime.now());
                                    return medicineRepository.save(medicine)
                                            .map(saved -> {
                                                ApiResponse res = new ApiResponse();
                                                res.setStatus(true);
                                                res.setMessage("Medicine has transaction history and cannot be deleted permanently. It has been deactivated instead.");
                                                return res;
                                            });
                                } else {
                                    medicine.setIsDelete(true);
                                    medicine.setActive(false);
                                    medicine.setModifiedAt(LocalDateTime.now());
                                    return medicineRepository.save(medicine)
                                            .map(saved -> {
                                                ApiResponse res = new ApiResponse();
                                                res.setStatus(true);
                                                res.setMessage("Medicine deleted successfully");
                                                return res;
                                            });
                                }
                            });
                });
    }
}
