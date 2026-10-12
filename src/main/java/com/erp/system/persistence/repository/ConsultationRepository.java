package com.erp.system.persistence.repository;

import com.erp.system.persistence.entity.ConsultationEntity;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Repository
public interface ConsultationRepository extends R2dbcRepository<ConsultationEntity, UUID> {

    @Query("SELECT c.* FROM consultation c " +
           "WHERE (:patientId IS NULL OR c.patient_id = :patientId) " +
           "AND (:doctorId IS NULL OR c.doctor_id = :doctorId) " +
           "AND (:search IS NULL OR :search = '' " +
           "OR LOWER(c.chief_complaint) LIKE LOWER(:search) " +
           "OR LOWER(c.diagnosis) LIKE LOWER(:search) " +
           "OR LOWER(c.treatment_plan) LIKE LOWER(:search)) " +
           "AND c.is_delete = false " +
           "ORDER BY c.created_at DESC " +
           "LIMIT :limit OFFSET :offset")
    Flux<ConsultationEntity> findAllBySearchAndPagination(UUID patientId, UUID doctorId, String search, int limit, long offset);

    @Query("SELECT COUNT(*) FROM consultation c " +
           "WHERE (:patientId IS NULL OR c.patient_id = :patientId) " +
           "AND (:doctorId IS NULL OR c.doctor_id = :doctorId) " +
           "AND (:search IS NULL OR :search = '' " +
           "OR LOWER(c.chief_complaint) LIKE LOWER(:search) " +
           "OR LOWER(c.diagnosis) LIKE LOWER(:search) " +
           "OR LOWER(c.treatment_plan) LIKE LOWER(:search)) " +
           "AND c.is_delete = false")
    Mono<Long> countBySearch(UUID patientId, UUID doctorId, String search);
    reactor.core.publisher.Mono<Long> countByIsDeleteFalse();
}
