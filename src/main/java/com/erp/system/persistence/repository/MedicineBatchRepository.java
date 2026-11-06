package com.erp.system.persistence.repository;

import com.erp.system.persistence.entity.MedicineBatchEntity;
import org.springframework.data.r2dbc.repository.Modifying;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.util.UUID;

@Repository
public interface MedicineBatchRepository extends R2dbcRepository<MedicineBatchEntity, UUID> {

    Mono<MedicineBatchEntity> findByUuidAndIsDeleteFalse(UUID uuid);

    Flux<MedicineBatchEntity> findByMedicineIdAndIsDeleteFalseOrderByExpiryDateAsc(UUID medicineId);

    Flux<MedicineBatchEntity> findByMedicineIdAndActiveTrueAndIsDeleteFalseAndAvailableQuantityGreaterThanOrderByExpiryDateAsc(UUID medicineId, int quantity);

    Mono<Boolean> existsByMedicineIdAndBatchNumberIgnoreCaseAndIsDeleteFalse(UUID medicineId, String batchNumber);

    Mono<MedicineBatchEntity> findByMedicineIdAndBatchNumberIgnoreCaseAndIsDeleteFalse(UUID medicineId, String batchNumber);

    Mono<Boolean> existsByMedicineIdAndIsDeleteFalse(UUID medicineId);

    @Modifying
    @Query("UPDATE medicine_batch SET available_quantity = available_quantity - :qty, modified_at = CURRENT_TIMESTAMP " +
           "WHERE uuid = :batchId AND available_quantity >= :qty AND is_delete = false")
    Mono<Integer> deductStock(UUID batchId, int qty);

    @Modifying
    @Query("UPDATE medicine_batch SET available_quantity = available_quantity + :qty, modified_at = CURRENT_TIMESTAMP " +
           "WHERE uuid = :batchId AND is_delete = false")
    Mono<Integer> addStock(UUID batchId, int qty);

    @Query("SELECT * FROM medicine_batch " +
           "WHERE is_delete = false AND active = true AND available_quantity > 0 " +
           "AND expiry_date BETWEEN :startDate AND :endDate " +
           "ORDER BY expiry_date ASC")
    Flux<MedicineBatchEntity> findExpiringBatches(LocalDate startDate, LocalDate endDate);

    @Query("SELECT * FROM medicine_batch " +
           "WHERE is_delete = false AND available_quantity > 0 " +
           "AND expiry_date < :currentDate " +
           "ORDER BY expiry_date ASC")
    Flux<MedicineBatchEntity> findExpiredBatches(LocalDate currentDate);
}

