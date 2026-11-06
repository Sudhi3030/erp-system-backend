package com.erp.system.persistence.repository;

import com.erp.system.persistence.entity.PatientMedicineIssueItemEntity;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Repository
public interface PatientMedicineIssueItemRepository extends R2dbcRepository<PatientMedicineIssueItemEntity, UUID> {

    Flux<PatientMedicineIssueItemEntity> findByIssueIdAndIsDeleteFalse(UUID issueId);

    Mono<Boolean> existsByMedicineIdAndIsDeleteFalse(UUID medicineId);

    Mono<Boolean> existsByBatchIdAndIsDeleteFalse(UUID batchId);
}

