package com.erp.system.persistence.repository;

import com.erp.system.persistence.entity.MedicinePurchaseItemEntity;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Repository
public interface MedicinePurchaseItemRepository extends R2dbcRepository<MedicinePurchaseItemEntity, UUID> {

    Flux<MedicinePurchaseItemEntity> findByPurchaseIdAndIsDeleteFalse(UUID purchaseId);

    Mono<Boolean> existsByMedicineIdAndIsDeleteFalse(UUID medicineId);
}

