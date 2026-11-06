package com.erp.system.persistence.repository;

import com.erp.system.persistence.entity.MedicineStockMovementEntity;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Repository
public interface MedicineStockMovementRepository extends R2dbcRepository<MedicineStockMovementEntity, UUID> {

    Flux<MedicineStockMovementEntity> findByMedicineIdAndIsDeleteFalseOrderByCreatedAtDesc(UUID medicineId);

    Flux<MedicineStockMovementEntity> findByBatchIdAndIsDeleteFalseOrderByCreatedAtDesc(UUID batchId);

    @Query("SELECT * FROM medicine_stock_movement " +
           "WHERE (:medicineId::uuid IS NULL OR medicine_id = :medicineId::uuid) " +
           "AND (:movementType IS NULL OR :movementType = '' OR movement_type = :movementType) " +
           "AND is_delete = false " +
           "ORDER BY created_at DESC LIMIT :limit OFFSET :offset")
    Flux<MedicineStockMovementEntity> findMovements(UUID medicineId, String movementType, int limit, long offset);

    @Query("SELECT COUNT(*) FROM medicine_stock_movement " +
           "WHERE (:medicineId::uuid IS NULL OR medicine_id = :medicineId::uuid) " +
           "AND (:movementType IS NULL OR :movementType = '' OR movement_type = :movementType) " +
           "AND is_delete = false")
    Mono<Long> countMovements(UUID medicineId, String movementType);
}

