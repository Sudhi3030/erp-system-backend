package com.erp.system.persistence.repository;

import com.erp.system.payload.response.IncentiveConfigResponse;
import com.erp.system.persistence.entity.IncentiveConfigEntity;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface IncentiveConfigRepository extends R2dbcRepository<IncentiveConfigEntity, UUID> {

    @Query("SELECT ic.uuid as uuid, ic.doctor_id as doctorId, u.name as doctorName, " +
           "ic.target_amount as targetAmount, ic.incentive_percentage as incentivePercentage, " +
           "ic.effective_date as effectiveDate, ic.active as active, " +
           "ic.created_at as createdAt, ic.modified_at as modifiedAt " +
           "FROM incentive_config ic " +
           "JOIN doctor d ON ic.doctor_id = d.uuid " +
           "JOIN users u ON d.user_id = u.id " +
           "WHERE (:search IS NULL OR :search = '' OR LOWER(u.name) LIKE LOWER(:search)) " +
           "AND ic.is_delete = false " +
           "ORDER BY ic.effective_date DESC, ic.created_at DESC " +
           "LIMIT :limit OFFSET :offset")
    Flux<IncentiveConfigResponse> findAllBySearchAndPagination(String search, int limit, long offset);

    @Query("SELECT COUNT(*) " +
           "FROM incentive_config ic " +
           "JOIN doctor d ON ic.doctor_id = d.uuid " +
           "JOIN users u ON d.user_id = u.id " +
           "WHERE (:search IS NULL OR :search = '' OR LOWER(u.name) LIKE LOWER(:search)) " +
           "AND ic.is_delete = false")
    Mono<Long> countBySearch(String search);

    @Query("SELECT ic.uuid as uuid, ic.doctor_id as doctorId, u.name as doctorName, " +
           "ic.target_amount as targetAmount, ic.incentive_percentage as incentivePercentage, " +
           "ic.effective_date as effectiveDate, ic.active as active, " +
           "ic.created_at as createdAt, ic.modified_at as modifiedAt " +
           "FROM incentive_config ic " +
           "JOIN doctor d ON ic.doctor_id = d.uuid " +
           "JOIN users u ON d.user_id = u.id " +
           "WHERE ic.uuid = :id AND ic.is_delete = false")
    Mono<IncentiveConfigResponse> findJoinedById(UUID id);

    @Query("SELECT ic.uuid as uuid, ic.doctor_id as doctorId, u.name as doctorName, " +
           "ic.target_amount as targetAmount, ic.incentive_percentage as incentivePercentage, " +
           "ic.effective_date as effectiveDate, ic.active as active, " +
           "ic.created_at as createdAt, ic.modified_at as modifiedAt " +
           "FROM incentive_config ic " +
           "JOIN doctor d ON ic.doctor_id = d.uuid " +
           "JOIN users u ON d.user_id = u.id " +
           "WHERE ic.doctor_id = :doctorId AND ic.is_delete = false " +
           "ORDER BY ic.effective_date DESC")
    Flux<IncentiveConfigResponse> findByDoctorIdAndIsDeleteFalse(UUID doctorId);
}
