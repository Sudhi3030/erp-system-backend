package com.erp.system.persistence.repository;

import com.erp.system.persistence.entity.TherapyAssignmentEntity;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Repository
public interface TherapyAssignmentRepository extends R2dbcRepository<TherapyAssignmentEntity, UUID> {

    @Query("SELECT ta.* FROM therapy_assignment ta " +
           "WHERE (:patientId IS NULL OR ta.patient_id = :patientId) " +
           "AND (:search IS NULL OR :search = '' " +
           "OR LOWER(ta.assignment_type) LIKE LOWER(:search) " +
           "OR LOWER(ta.status) LIKE LOWER(:search)) " +
           "AND ta.is_delete = false " +
           "ORDER BY ta.assigned_date DESC, ta.created_at DESC " +
           "LIMIT :limit OFFSET :offset")
    Flux<TherapyAssignmentEntity> findAllBySearchAndPagination(UUID patientId, String search, int limit, long offset);

    @Query("SELECT COUNT(*) FROM therapy_assignment ta " +
           "WHERE (:patientId IS NULL OR ta.patient_id = :patientId) " +
           "AND (:search IS NULL OR :search = '' " +
           "OR LOWER(ta.assignment_type) LIKE LOWER(:search) " +
           "OR LOWER(ta.status) LIKE LOWER(:search)) " +
           "AND ta.is_delete = false")
    Mono<Long> countBySearch(UUID patientId, String search);
}
