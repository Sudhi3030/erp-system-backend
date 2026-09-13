package com.erp.system.persistence.repository;

import com.erp.system.payload.response.AppointmentResponse;
import com.erp.system.persistence.entity.AppointmentEntity;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface AppointmentRepository extends R2dbcRepository<AppointmentEntity, UUID> {

    @Query("SELECT a.uuid as uuid, a.patient_id as patientId, p.name as patientName, " +
           "a.doctor_id as doctorId, COALESCE(d.name, u.name) as doctorName, a.appointment_date as appointmentDate, " +
           "a.appointment_time as appointmentTime, a.status as status, a.cancel_reason as cancelReason, " +
           "a.delete_reason as deleteReason, d.fees as fees, a.active as active, " +
           "a.created_at as createdAt, a.modified_at as modifiedAt " +
           "FROM appointment a " +
           "JOIN patient p ON a.patient_id = p.uuid " +
           "JOIN doctor d ON a.doctor_id = d.uuid " +
           "LEFT JOIN users u ON d.user_id = u.id " +
           "WHERE (:search IS NULL OR :search = '' " +
           "OR LOWER(p.name) LIKE LOWER(:search) " +
           "OR LOWER(COALESCE(d.name, u.name)) LIKE LOWER(:search) " +
           "OR LOWER(a.status) LIKE LOWER(:search)) " +
           "AND a.is_delete = false " +
           "ORDER BY a.appointment_date DESC, a.appointment_time DESC " +
           "LIMIT :limit OFFSET :offset")
    Flux<AppointmentResponse> findAllBySearchAndPagination(String search, int limit, long offset);

    @Query("SELECT COUNT(*) " +
           "FROM appointment a " +
           "JOIN patient p ON a.patient_id = p.uuid " +
           "JOIN doctor d ON a.doctor_id = d.uuid " +
           "LEFT JOIN users u ON d.user_id = u.id " +
           "WHERE (:search IS NULL OR :search = '' " +
           "OR LOWER(p.name) LIKE LOWER(:search) " +
           "OR LOWER(COALESCE(d.name, u.name)) LIKE LOWER(:search) " +
           "OR LOWER(a.status) LIKE LOWER(:search)) " +
           "AND a.is_delete = false")
    Mono<Long> countBySearch(String search);

    @Query("SELECT a.uuid as uuid, a.patient_id as patientId, p.name as patientName, " +
           "a.doctor_id as doctorId, COALESCE(d.name, u.name) as doctorName, a.appointment_date as appointmentDate, " +
           "a.appointment_time as appointmentTime, a.status as status, a.cancel_reason as cancelReason, " +
           "a.delete_reason as deleteReason, d.fees as fees, a.active as active, " +
           "a.created_at as createdAt, a.modified_at as modifiedAt " +
           "FROM appointment a " +
           "JOIN patient p ON a.patient_id = p.uuid " +
           "JOIN doctor d ON a.doctor_id = d.uuid " +
           "LEFT JOIN users u ON d.user_id = u.id " +
           "WHERE a.uuid = :id AND a.is_delete = false")
    Mono<AppointmentResponse> findJoinedById(UUID id);
}
