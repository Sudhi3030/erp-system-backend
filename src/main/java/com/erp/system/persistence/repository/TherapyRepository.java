package com.erp.system.persistence.repository;

import com.erp.system.persistence.entity.TherapyEntity;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Repository
public interface TherapyRepository extends R2dbcRepository<TherapyEntity, UUID> {

    Mono<Boolean> existsByNameIgnoreCaseAndIsDeleteFalse(String name);

    Flux<TherapyEntity> findByIsDeleteFalseOrderByNameAsc();

    Mono<Boolean> existsByNameIgnoreCaseAndUuidNotAndIsDeleteFalse(String name, UUID uuid);

    @Query("SELECT * FROM therapy t " +
           "WHERE (:search IS NULL OR :search = '' " +
           "OR LOWER(t.name) LIKE LOWER(:search)) " +
           "AND t.is_delete = false " +
           "ORDER BY t.name ASC " +
           "LIMIT :limit OFFSET :offset")
    Flux<TherapyEntity> findAllBySearchAndPagination(String search, int limit, long offset);

    @Query("SELECT COUNT(*) FROM therapy t " +
           "WHERE (:search IS NULL OR :search = '' " +
           "OR LOWER(t.name) LIKE LOWER(:search)) " +
           "AND t.is_delete = false")
    Mono<Long> countBySearch(String search);
}
