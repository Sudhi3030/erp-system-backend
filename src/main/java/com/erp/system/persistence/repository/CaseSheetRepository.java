package com.erp.system.persistence.repository;

import com.erp.system.persistence.entity.CaseSheetEntity;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Repository
public interface CaseSheetRepository extends R2dbcRepository<CaseSheetEntity, UUID> {

    Flux<CaseSheetEntity> findByPatientIdAndIsDeleteFalseOrderByCreatedAtDesc(UUID patientId);

    Mono<CaseSheetEntity> findFirstByPatientIdAndIsDeleteFalseOrderByCreatedAtDesc(UUID patientId);

    @Query("SELECT cs.* FROM case_sheet cs " +
           "JOIN patient p ON cs.patient_id = p.uuid " +
           "WHERE (p.patient_id = :patientIdentifier OR p.id_number = :patientIdentifier OR CAST(p.uuid AS TEXT) = :patientIdentifier) " +
           "AND cs.is_delete = false " +
           "ORDER BY cs.created_at DESC")
    Flux<CaseSheetEntity> findByPatientIdentifier(String patientIdentifier);
}
