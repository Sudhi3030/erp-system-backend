package com.erp.system.service.medicine.impl;

import com.erp.system.constants.MessageKeyConstants;
import com.erp.system.exception.BadRequestException;
import com.erp.system.exception.DuplicateResourceException;
import com.erp.system.exception.ResourceNotFoundException;
import com.erp.system.payload.request.CreateMedicineRequest;
import com.erp.system.payload.request.UpdateMedicineRequest;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import com.erp.system.payload.response.MedicineResponse;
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
public class MedicineServiceImpl implements MedicineService {

    private final MedicineRepository medicineRepository;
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

                    MedicineEntity entity = new MedicineEntity();
                    entity.setMedicineName(name);
                    entity.setGenericName(request.getGenericName() != null ? request.getGenericName().trim() : null);
                    entity.setCategory(request.getCategory() != null ? request.getCategory().trim() : null);
                    entity.setBrandName(request.getBrandName() != null ? request.getBrandName().trim() : null);
                    entity.setManufacturer(request.getManufacturer() != null ? request.getManufacturer().trim() : null);
                    entity.setDescription(request.getDescription());
                    entity.setUnit(request.getUnit().trim());
                    entity.setPurchasePrice(request.getPurchasePrice() != null ? request.getPurchasePrice() : BigDecimal.ZERO);
                    entity.setSellingPrice(request.getSellingPrice() != null ? request.getSellingPrice() : BigDecimal.ZERO);
                    entity.setMinimumStockLevel(request.getMinimumStockLevel() != null ? request.getMinimumStockLevel() : 10);
                    entity.setActive(true);
                    entity.setIsDelete(false);
                    entity.setUserId(request.getUserId());
                    entity.setCreatedBy(request.getUserId());
                    entity.setModifiedBy(request.getUserId());
                    entity.setCreatedAt(LocalDateTime.now());
                    entity.setModifiedAt(LocalDateTime.now());

                    return medicineRepository.save(entity)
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
                        if (request.getPurchasePrice() != null) {
                            entity.setPurchasePrice(request.getPurchasePrice());
                        }
                        if (request.getSellingPrice() != null) {
                            entity.setSellingPrice(request.getSellingPrice());
                        }
                        if (request.getMinimumStockLevel() != null) {
                            entity.setMinimumStockLevel(request.getMinimumStockLevel());
                        }
                        if (request.getActive() != null) {
                            entity.setActive(request.getActive());
                        }

                        entity.setModifiedBy(request.getUserId());
                        entity.setModifiedAt(LocalDateTime.now());

                        return medicineRepository.save(entity)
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
        return medicineRepository.findByUuidAndIsDeleteFalse(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.MEDICINE_NOT_FOUND)))
                .flatMap(this::enrichWithStock)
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

        return medicineRepository.searchMedicines(search, active, limit, offset)
                .flatMap(this::enrichWithStock)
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
        return medicineRepository.findByActiveTrueAndIsDeleteFalseOrderByMedicineNameAsc()
                .flatMap(this::enrichWithStock)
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
                    // Check whether this medicine has batches, purchases or issues
                    Mono<Boolean> hasBatches = medicineBatchRepository.existsByMedicineIdAndIsDeleteFalse(id);
                    Mono<Boolean> hasPurchases = purchaseItemRepository.existsByMedicineIdAndIsDeleteFalse(id);
                    Mono<Boolean> hasIssues = issueItemRepository.existsByMedicineIdAndIsDeleteFalse(id);

                    return Mono.zip(hasBatches, hasPurchases, hasIssues)
                            .flatMap(tuple -> {
                                boolean hasTransactions = tuple.getT1() || tuple.getT2() || tuple.getT3();
                                if (hasTransactions) {
                                    // Soft deactivate instead of permanent deletion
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
                                    // Safe to soft-delete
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

    private Mono<MedicineResponse> enrichWithStock(MedicineEntity entity) {
        return medicineBatchRepository.findByMedicineIdAndActiveTrueAndIsDeleteFalseAndAvailableQuantityGreaterThanOrderByExpiryDateAsc(
                        entity.getUuid(), 0)
                .filter(b -> b.getExpiryDate() == null || !b.getExpiryDate().isBefore(LocalDate.now()))
                .map(MedicineBatchEntity::getAvailableQuantity)
                .reduce(0, Integer::sum)
                .map(stock -> MedicineResponse.builder()
                        .uuid(entity.getUuid())
                        .medicineName(entity.getMedicineName())
                        .genericName(entity.getGenericName())
                        .category(entity.getCategory())
                        .brandName(entity.getBrandName())
                        .manufacturer(entity.getManufacturer())
                        .description(entity.getDescription())
                        .unit(entity.getUnit())
                        .purchasePrice(entity.getPurchasePrice())
                        .sellingPrice(entity.getSellingPrice())
                        .minimumStockLevel(entity.getMinimumStockLevel())
                        .availableStock(stock)
                        .active(entity.getActive())
                        .createdAt(entity.getCreatedAt())
                        .modifiedAt(entity.getModifiedAt())
                        .build());
    }
}

