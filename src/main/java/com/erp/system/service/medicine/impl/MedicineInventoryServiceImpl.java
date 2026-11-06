package com.erp.system.service.medicine.impl;

import com.erp.system.constants.MessageKeyConstants;
import com.erp.system.exception.BadRequestException;
import com.erp.system.exception.ResourceNotFoundException;
import com.erp.system.payload.request.StockAdjustmentRequest;
import com.erp.system.payload.response.*;
import com.erp.system.persistence.custom.repository.MedicineCustomRepository;
import com.erp.system.persistence.entity.MedicineBatchEntity;
import com.erp.system.persistence.entity.MedicineEntity;
import com.erp.system.persistence.entity.MedicineStockMovementEntity;
import com.erp.system.persistence.repository.MedicineBatchRepository;
import com.erp.system.persistence.repository.MedicineRepository;
import com.erp.system.persistence.repository.MedicineStockMovementRepository;
import com.erp.system.service.medicine.MedicineInventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class MedicineInventoryServiceImpl implements MedicineInventoryService {

    private final MedicineCustomRepository medicineCustomRepository;
    private final MedicineBatchRepository medicineBatchRepository;
    private final MedicineRepository medicineRepository;
    private final MedicineStockMovementRepository movementRepository;

    @Override
    public Mono<ApiGetResponse> getStockSummaries(String search, String status, int page, int size) {
        int limit = size > 0 ? size : 10;
        long offset = (long) Math.max(page, 0) * limit;

        return medicineCustomRepository.getStockSummaries(search, status, limit, offset)
                .collectList()
                .zipWith(medicineCustomRepository.countStockSummaries(search, status))
                .map(tuple -> {
                    List<MedicineStockSummaryResponse> list = tuple.getT1();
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
    public Mono<ApiGetResponse> getLowStockMedicines(String search, int page, int size) {
        return getStockSummaries(search, "LOW_STOCK", page, size);
    }

    @Override
    public Mono<ApiGetResponse> getExpiringBatches(Integer daysThreshold, int page, int size) {
        int limit = size > 0 ? size : 10;
        long offset = (long) Math.max(page, 0) * limit;
        int days = daysThreshold != null ? daysThreshold : 90;

        return medicineCustomRepository.getExpiryAlerts(days, limit, offset)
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
    public Mono<ApiGetResponse> getBatchesByMedicine(UUID medicineId) {
        LocalDate today = LocalDate.now();
        return medicineBatchRepository.findByMedicineIdAndIsDeleteFalseOrderByExpiryDateAsc(medicineId)
                .flatMap(batch -> medicineRepository.findByUuidAndIsDeleteFalse(batch.getMedicineId())
                        .map(MedicineEntity::getMedicineName)
                        .defaultIfEmpty("Unknown")
                        .map(medName -> {
                            long daysRemaining = batch.getExpiryDate() != null
                                    ? ChronoUnit.DAYS.between(today, batch.getExpiryDate())
                                    : 0L;
                            boolean isExpired = batch.getExpiryDate() != null && batch.getExpiryDate().isBefore(today);

                            return MedicineBatchResponse.builder()
                                    .uuid(batch.getUuid())
                                    .medicineId(batch.getMedicineId())
                                    .medicineName(medName)
                                    .batchNumber(batch.getBatchNumber())
                                    .expiryDate(batch.getExpiryDate())
                                    .manufacturingDate(batch.getManufacturingDate())
                                    .purchasePrice(batch.getPurchasePrice())
                                    .sellingPrice(batch.getSellingPrice())
                                    .initialQuantity(batch.getInitialQuantity())
                                    .availableQuantity(batch.getAvailableQuantity())
                                    .supplierName(batch.getSupplierName())
                                    .purchaseReference(batch.getPurchaseReference())
                                    .active(batch.getActive())
                                    .isExpired(isExpired)
                                    .daysUntilExpiry(daysRemaining)
                                    .createdAt(batch.getCreatedAt())
                                    .modifiedAt(batch.getModifiedAt())
                                    .build();
                        }))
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
    public Mono<ApiGetResponse> getStockMovements(UUID medicineId, String movementType, int page, int size) {
        int limit = size > 0 ? size : 20;
        long offset = (long) Math.max(page, 0) * limit;

        return movementRepository.findMovements(medicineId, movementType, limit, offset)
                .flatMap(movement -> Mono.zip(
                        medicineRepository.findByUuidAndIsDeleteFalse(movement.getMedicineId())
                                .map(MedicineEntity::getMedicineName)
                                .defaultIfEmpty("Unknown"),
                        movement.getBatchId() != null
                                ? medicineBatchRepository.findByUuidAndIsDeleteFalse(movement.getBatchId())
                                .map(MedicineBatchEntity::getBatchNumber)
                                .defaultIfEmpty("-")
                                : Mono.just("-")
                ).map(tuple -> MedicineStockMovementResponse.builder()
                        .uuid(movement.getUuid())
                        .medicineId(movement.getMedicineId())
                        .medicineName(tuple.getT1())
                        .batchId(movement.getBatchId())
                        .batchNumber(tuple.getT2())
                        .movementType(movement.getMovementType())
                        .quantity(movement.getQuantity())
                        .balanceAfter(movement.getBalanceAfter())
                        .unitPrice(movement.getUnitPrice())
                        .referenceId(movement.getReferenceId())
                        .referenceType(movement.getReferenceType())
                        .reason(movement.getReason())
                        .createdAt(movement.getCreatedAt())
                        .build()))
                .collectList()
                .zipWith(movementRepository.countMovements(medicineId, movementType))
                .map(tuple -> {
                    List<MedicineStockMovementResponse> list = tuple.getT1();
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
    @Transactional
    public Mono<ApiResponse> adjustStock(StockAdjustmentRequest request) {
        return medicineBatchRepository.findByUuidAndIsDeleteFalse(request.getBatchId())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.BATCH_NOT_FOUND)))
                .flatMap(batch -> {
                    int adjustment = request.getQuantity();
                    int currentAvail = batch.getAvailableQuantity() != null ? batch.getAvailableQuantity() : 0;
                    int newBalance = currentAvail + adjustment;

                    if (newBalance < 0) {
                        return Mono.error(new BadRequestException(MessageKeyConstants.INSUFFICIENT_STOCK));
                    }

                    Mono<Integer> updateMono = adjustment >= 0
                            ? medicineBatchRepository.addStock(batch.getUuid(), adjustment)
                            : medicineBatchRepository.deductStock(batch.getUuid(), Math.abs(adjustment));

                    return updateMono.flatMap(rowsUpdated -> {
                        if (rowsUpdated == 0) {
                            return Mono.error(new BadRequestException(MessageKeyConstants.INSUFFICIENT_STOCK));
                        }

                        MedicineStockMovementEntity movement = new MedicineStockMovementEntity();
                        movement.setMedicineId(batch.getMedicineId());
                        movement.setBatchId(batch.getUuid());
                        movement.setMovementType(request.getMovementType());
                        movement.setQuantity(adjustment);
                        movement.setBalanceAfter(newBalance);
                        movement.setUnitPrice(batch.getSellingPrice());
                        movement.setReferenceId(batch.getUuid());
                        movement.setReferenceType("MANUAL_ADJUSTMENT");
                        movement.setReason(request.getReason());
                        movement.setActive(true);
                        movement.setIsDelete(false);
                        movement.setUserId(request.getUserId());
                        movement.setCreatedBy(request.getUserId());
                        movement.setModifiedBy(request.getUserId());
                        movement.setCreatedAt(LocalDateTime.now());
                        movement.setModifiedAt(LocalDateTime.now());

                        return movementRepository.save(movement)
                                .map(saved -> {
                                    ApiResponse res = new ApiResponse();
                                    res.setStatus(true);
                                    res.setMessage("Stock adjustment recorded successfully");
                                    return res;
                                });
                    });
                });
    }
}

