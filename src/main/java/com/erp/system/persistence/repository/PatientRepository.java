package com.erp.system.persistence.repository;

import com.erp.system.persistence.entity.PatientEntity;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface PatientRepository extends R2dbcRepository<PatientEntity, UUID> {

    @Query("SELECT * FROM patient WHERE (:search IS NULL OR :search = '' OR LOWER(name) LIKE LOWER(:search) OR LOWER(phone_number) LIKE LOWER(:search) OR LOWER(email) LIKE LOWER(:search) OR LOWER(patient_id) LIKE LOWER(:search) OR LOWER(id_number) LIKE LOWER(:search)) AND is_delete = false ORDER BY created_at DESC LIMIT :limit OFFSET :offset")
    Flux<PatientEntity> findAllBySearchAndPagination(String search, int limit, long offset);

    @Query("SELECT COUNT(*) FROM patient WHERE (:search IS NULL OR :search = '' OR LOWER(name) LIKE LOWER(:search) OR LOWER(phone_number) LIKE LOWER(:search) OR LOWER(email) LIKE LOWER(:search) OR LOWER(patient_id) LIKE LOWER(:search) OR LOWER(id_number) LIKE LOWER(:search)) AND is_delete = false")
    Mono<Long> countBySearch(String search);


    @Query("SELECT COUNT(*) > 0 FROM patient " +
           "WHERE (:userId::uuid IS NULL OR user_id IS NULL OR user_id = :userId::uuid) " +
           "AND is_delete = false " +
           "AND (" +
           "  (:email IS NOT NULL AND :email <> '' AND LOWER(email) = LOWER(:email)) " +
           "  OR " +
           "  (:phoneNumber IS NOT NULL AND :phoneNumber <> '' AND phone_number = :phoneNumber)" +
           ")")
    Mono<Boolean> existsByUserIdAndEmailOrPhone(UUID userId, String email, String phoneNumber);

    @Query("SELECT COUNT(*) > 0 FROM patient " +
           "WHERE (:userId::uuid IS NULL OR user_id IS NULL OR user_id = :userId::uuid) " +
           "AND uuid <> :excludeUuid " +
           "AND is_delete = false " +
           "AND (" +
           "  (:email IS NOT NULL AND :email <> '' AND LOWER(email) = LOWER(:email)) " +
           "  OR " +
           "  (:phoneNumber IS NOT NULL AND :phoneNumber <> '' AND phone_number = :phoneNumber)" +
           ")")
    Mono<Boolean> existsByUserIdAndEmailOrPhoneExcludingUuid(UUID userId, String email, String phoneNumber, UUID excludeUuid);

    Mono<Boolean> existsByPhoneNumberAndIsDeleteFalse(String phoneNumber);


    Mono<Boolean> existsByEmailAndIsDeleteFalse(String email);

    @Query("SELECT id_number FROM patient WHERE id_number LIKE :prefixPattern ORDER BY id_number DESC LIMIT 1")
    Mono<String> findLatestIdNumberByPrefix(String prefixPattern);

    @Query("SELECT * FROM patient WHERE (patient_id = :identifier OR id_number = :identifier) AND is_delete = false LIMIT 1")
    Mono<PatientEntity> findByPatientIdOrIdNumber(String identifier);

    reactor.core.publisher.Mono<Long> countByIsDeleteFalse();
}
