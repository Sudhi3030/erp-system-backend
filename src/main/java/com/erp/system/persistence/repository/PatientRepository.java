package com.erp.system.persistence.repository;

import com.erp.system.persistence.entity.PatientEntity;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface PatientRepository extends R2dbcRepository<PatientEntity, UUID> {

    @Query("SELECT * FROM patient WHERE (:search IS NULL OR :search = '' OR LOWER(name) LIKE LOWER(:search) OR LOWER(phone_number) LIKE LOWER(:search) OR LOWER(email) LIKE LOWER(:search)) AND is_delete = false ORDER BY created_at DESC LIMIT :limit OFFSET :offset")
    Flux<PatientEntity> findAllBySearchAndPagination(String search, int limit, long offset);

    @Query("SELECT COUNT(*) FROM patient WHERE (:search IS NULL OR :search = '' OR LOWER(name) LIKE LOWER(:search) OR LOWER(phone_number) LIKE LOWER(:search) OR LOWER(email) LIKE LOWER(:search)) AND is_delete = false")
    Mono<Long> countBySearch(String search);

    Mono<Boolean> existsByPhoneNumberAndIsDeleteFalse(String phoneNumber);

    Mono<Boolean> existsByEmailAndIsDeleteFalse(String email);

    @Query("SELECT id_number FROM patient WHERE id_number LIKE :prefixPattern ORDER BY id_number DESC LIMIT 1")
    Mono<String> findLatestIdNumberByPrefix(String prefixPattern);
    reactor.core.publisher.Mono<Long> countByIsDeleteFalse();
}
