package com.erp.system.service.medicine.impl;

import com.erp.system.constants.MessageKeyConstants;
import com.erp.system.exception.BadRequestException;
import com.erp.system.exception.ResourceNotFoundException;
import com.erp.system.payload.request.StockAdjustmentRequest;
import com.erp.system.payload.response.*;
import com.erp.system.persistence.custom.repository.MedicineCustomRepository;
import com.erp.system.persistence.entity.MedicineStockMovementEntity;
import com.erp.system.persistence.repository.MedicineBatchRepository;
import com.erp.system.persistence.repository.MedicineStockMovementRepository;
import com.erp.system.service.medicine.MedicineInventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class MedicineInventoryServiceImpl implements MedicineInventoryService {

    private final MedicineCustomRepository medicineCustomRepository;
    private final MedicineBatchRepository medicineBatchRepository;
    private final MedicineStockMovementRepository movementRepository;
    private final com.erp.system.persistence.repository.MedicineRepository medicineRepository;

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
        return getStockSummaries(search, "OUT_OF_STOCK", page, size);
    }

    @Override
    public Mono<ApiGetResponse> getOutOfStockMedicines(String search, int page, int size) {
        return getStockSummaries(search, "OUT_OF_STOCK", page, size);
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
        return medicineCustomRepository.getBatchesByMedicineWithDetails(medicineId)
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

        return medicineCustomRepository.getStockMovementsWithDetails(medicineId, movementType, limit, offset)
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

                        Mono<Integer> medSyncMono = adjustment >= 0
                                ? medicineRepository.addMedicineStock(batch.getMedicineId(), adjustment)
                                : medicineRepository.deductMedicineStock(batch.getMedicineId(), Math.abs(adjustment));
                        Mono<Void> syncDone = medSyncMono != null ? medSyncMono.then() : Mono.empty();

                        return syncDone.then(movementRepository.save(movement))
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
