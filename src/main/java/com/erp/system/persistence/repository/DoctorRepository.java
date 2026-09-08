package com.erp.system.persistence.repository;

import com.erp.system.payload.response.DoctorResponse;
import com.erp.system.persistence.entity.DoctorEntity;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface DoctorRepository extends R2dbcRepository<DoctorEntity, UUID> {

    @Query("SELECT d.uuid as uuid, u.id as userId, u.name as name, u.email as email, u.phone as phone, u.photo as photo, u.active as active, " +
           "d.speciality as speciality, d.degree as degree, d.experience as experience, d.fees as fees, d.salary as salary, " +
           "d.address1 as address1, d.address2 as address2, d.about as about, d.available as available, d.created_at as createdAt, d.modified_at as modifiedAt " +
           "FROM doctor d " +
           "JOIN users u ON d.user_id = u.id " +
           "WHERE (:search IS NULL OR :search = '' OR LOWER(u.name) LIKE LOWER(:search) OR LOWER(u.email) LIKE LOWER(:search) OR LOWER(d.speciality) LIKE LOWER(:search)) AND d.is_delete = false " +
           "ORDER BY u.created_at DESC LIMIT :limit OFFSET :offset")
    Flux<DoctorResponse> findAllBySearchAndPagination(String search, int limit, long offset);

    @Query("SELECT COUNT(*) " +
           "FROM doctor d " +
           "JOIN users u ON d.user_id = u.id " +
           "WHERE (:search IS NULL OR :search = '' OR LOWER(u.name) LIKE LOWER(:search) OR LOWER(u.email) LIKE LOWER(:search) OR LOWER(d.speciality) LIKE LOWER(:search)) AND d.is_delete = false")
    Mono<Long> countBySearch(String search);

    @Query("SELECT d.uuid as uuid, u.id as userId, u.name as name, u.email as email, u.phone as phone, u.photo as photo, u.active as active, " +
           "d.speciality as speciality, d.degree as degree, d.experience as experience, d.fees as fees, d.salary as salary, " +
           "d.address1 as address1, d.address2 as address2, d.about as about, d.available as available, d.created_at as createdAt, d.modified_at as modifiedAt " +
           "FROM doctor d " +
           "JOIN users u ON d.user_id = u.id " +
           "WHERE d.uuid = :id AND d.is_delete = false")
    Mono<DoctorResponse> findJoinedById(UUID id);
}
