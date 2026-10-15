package com.erp.system.persistence.repository;

import com.erp.system.payload.response.IncentiveApprovalResponse;
import com.erp.system.persistence.entity.IncentiveApprovalEntity;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface IncentiveApprovalRepository extends R2dbcRepository<IncentiveApprovalEntity, UUID> {

    @Query("SELECT ia.uuid as uuid, ia.doctor_id as doctorId, u.name as doctorName, " +
           "ia.period as period, ia.total_revenue as totalRevenue, " +
           "ia.target_amount as targetAmount, ia.incentive_percentage as incentivePercentage, " +
           "ia.calculated_incentive as calculatedIncentive, ia.status as status, " +
           "ia.remarks as remarks, ia.action_by as actionBy, ia.action_date as actionDate, " +
           "ia.active as active, ia.created_at as createdAt, ia.modified_at as modifiedAt " +
           "FROM incentive_approval ia " +
           "JOIN doctor d ON ia.doctor_id = d.uuid " +
           "JOIN users u ON d.user_id = u.id " +
           "WHERE (:search IS NULL OR :search = '' OR LOWER(u.name) LIKE LOWER(:search)) " +
           "AND (:status IS NULL OR :status = '' OR ia.status = :status) " +
           "AND (:period IS NULL OR :period = '' OR ia.period = :period) " +
           "AND ia.is_delete = false " +
           "ORDER BY ia.period DESC, ia.created_at DESC " +
           "LIMIT :limit OFFSET :offset")
    Flux<IncentiveApprovalResponse> findAllBySearchAndPagination(String search, String status, String period, int limit, long offset);

    @Query("SELECT COUNT(*) " +
           "FROM incentive_approval ia " +
           "JOIN doctor d ON ia.doctor_id = d.uuid " +
           "JOIN users u ON d.user_id = u.id " +
           "WHERE (:search IS NULL OR :search = '' OR LOWER(u.name) LIKE LOWER(:search)) " +
           "AND (:status IS NULL OR :status = '' OR ia.status = :status) " +
           "AND (:period IS NULL OR :period = '' OR ia.period = :period) " +
           "AND ia.is_delete = false")
    Mono<Long> countBySearch(String search, String status, String period);

    @Query("SELECT ia.uuid as uuid, ia.doctor_id as doctorId, u.name as doctorName, " +
           "ia.period as period, ia.total_revenue as totalRevenue, " +
           "ia.target_amount as targetAmount, ia.incentive_percentage as incentivePercentage, " +
           "ia.calculated_incentive as calculatedIncentive, ia.status as status, " +
           "ia.remarks as remarks, ia.action_by as actionBy, ia.action_date as actionDate, " +
           "ia.active as active, ia.created_at as createdAt, ia.modified_at as modifiedAt " +
           "FROM incentive_approval ia " +
           "JOIN doctor d ON ia.doctor_id = d.uuid " +
           "JOIN users u ON d.user_id = u.id " +
           "WHERE ia.uuid = :id AND ia.is_delete = false")
    Mono<IncentiveApprovalResponse> findJoinedById(UUID id);

    @Query("SELECT ia.uuid as uuid, ia.doctor_id as doctorId, u.name as doctorName, " +
           "ia.period as period, ia.total_revenue as totalRevenue, " +
           "ia.target_amount as targetAmount, ia.incentive_percentage as incentivePercentage, " +
           "ia.calculated_incentive as calculatedIncentive, ia.status as status, " +
           "ia.remarks as remarks, ia.action_by as actionBy, ia.action_date as actionDate, " +
           "ia.active as active, ia.created_at as createdAt, ia.modified_at as modifiedAt " +
           "FROM incentive_approval ia " +
           "JOIN doctor d ON ia.doctor_id = d.uuid " +
           "JOIN users u ON d.user_id = u.id " +
           "WHERE ia.doctor_id = :doctorId AND ia.is_delete = false " +
           "ORDER BY ia.period DESC")
    Flux<IncentiveApprovalResponse> findByDoctorIdAndIsDeleteFalse(UUID doctorId);
}
