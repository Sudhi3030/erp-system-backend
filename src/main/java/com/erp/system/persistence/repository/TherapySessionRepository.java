package com.erp.system.persistence.repository;

import com.erp.system.persistence.entity.TherapySessionEntity;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Repository
public interface TherapySessionRepository extends R2dbcRepository<TherapySessionEntity, UUID> {

    @Query("SELECT ts.* FROM therapy_session ts " +
           "WHERE (:patientId IS NULL OR ts.patient_id = :patientId) " +
           "AND (:assignmentId IS NULL OR ts.therapy_assignment_id = :assignmentId) " +
           "AND (:status IS NULL OR ts.status = :status) " +
           "AND ts.is_delete = false " +
           "ORDER BY ts.session_number ASC, ts.created_at ASC " +
           "LIMIT :limit OFFSET :offset")
    Flux<TherapySessionEntity> findAllBySearchAndPagination(UUID patientId, UUID assignmentId, String status, int limit, long offset);

    @Query("SELECT COUNT(*) FROM therapy_session ts " +
           "WHERE (:patientId IS NULL OR ts.patient_id = :patientId) " +
           "AND (:assignmentId IS NULL OR ts.therapy_assignment_id = :assignmentId) " +
           "AND (:status IS NULL OR ts.status = :status) " +
           "AND ts.is_delete = false")
    Mono<Long> countBySearch(UUID patientId, UUID assignmentId, String status);

    Flux<TherapySessionEntity> findAllByTherapyAssignmentIdAndIsDeleteFalse(UUID assignmentId);
}
