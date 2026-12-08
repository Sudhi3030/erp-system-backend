package com.erp.system.persistence.repository;

import com.erp.system.persistence.entity.MedicineEntity;
import org.springframework.data.r2dbc.repository.Modifying;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Repository
public interface MedicineRepository extends R2dbcRepository<MedicineEntity, UUID> {

    Mono<MedicineEntity> findByUuidAndIsDeleteFalse(UUID uuid);

    Mono<Boolean> existsByMedicineNameIgnoreCaseAndIsDeleteFalse(String medicineName);

    Mono<Boolean> existsByMedicineNameIgnoreCaseAndUuidNotAndIsDeleteFalse(String medicineName, UUID excludeUuid);

    Flux<MedicineEntity> findByActiveTrueAndIsDeleteFalseOrderByMedicineNameAsc();

    @Modifying
    @Query("UPDATE medicine SET stock = GREATEST(GREATEST(COALESCE(total_stock, 0), COALESCE(stock, 0)) - :qty, 0), " +
           "total_stock = GREATEST(GREATEST(COALESCE(total_stock, 0), COALESCE(stock, 0)) - :qty, 0), modified_at = CURRENT_TIMESTAMP " +
           "WHERE uuid = :medicineId AND is_delete = false")
    Mono<Integer> deductMedicineStock(UUID medicineId, int qty);

    @Modifying
    @Query("UPDATE medicine SET stock = GREATEST(COALESCE(total_stock, 0), COALESCE(stock, 0)) + :qty, " +
           "total_stock = GREATEST(COALESCE(total_stock, 0), COALESCE(stock, 0)) + :qty, modified_at = CURRENT_TIMESTAMP " +
           "WHERE uuid = :medicineId AND is_delete = false")
    Mono<Integer> addMedicineStock(UUID medicineId, int qty);

    @Query("SELECT * FROM medicine WHERE (:search IS NULL OR :search = '' " +
           "OR LOWER(medicine_name) LIKE LOWER(:search) " +
           "OR LOWER(generic_name) LIKE LOWER(:search) " +
           "OR LOWER(category) LIKE LOWER(:search) " +
           "OR LOWER(brand_name) LIKE LOWER(:search) " +
           "OR LOWER(manufacturer) LIKE LOWER(:search)) " +
           "AND (:active IS NULL OR active = :active) " +
           "AND is_delete = false ORDER BY medicine_name ASC LIMIT :limit OFFSET :offset")
    Flux<MedicineEntity> searchMedicines(String search, Boolean active, int limit, long offset);

    @Query("SELECT COUNT(*) FROM medicine WHERE (:search IS NULL OR :search = '' " +
           "OR LOWER(medicine_name) LIKE LOWER(:search) " +
           "OR LOWER(generic_name) LIKE LOWER(:search) " +
           "OR LOWER(category) LIKE LOWER(:search) " +
           "OR LOWER(brand_name) LIKE LOWER(:search) " +
           "OR LOWER(manufacturer) LIKE LOWER(:search)) " +
           "AND (:active IS NULL OR active = :active) " +
           "AND is_delete = false")
    Mono<Long> countSearchMedicines(String search, Boolean active);
}

