package com.erp.system.persistence.repository;

import com.erp.system.persistence.entity.FollowUpEntity;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Repository
public interface FollowUpRepository extends R2dbcRepository<FollowUpEntity, UUID> {

    @Query("SELECT * FROM follow_ups f " +
           "WHERE (:search IS NULL OR :search = '' " +
           "OR LOWER(f.patient_name) LIKE LOWER(:search) " +
           "OR LOWER(f.type) LIKE LOWER(:search)) " +
           "AND f.is_delete = false " +
           "ORDER BY f.due_date ASC " +
           "LIMIT :limit OFFSET :offset")
    Flux<FollowUpEntity> findAllBySearchAndPagination(String search, int limit, long offset);

    @Query("SELECT COUNT(*) FROM follow_ups f " +
           "WHERE (:search IS NULL OR :search = '' " +
           "OR LOWER(f.patient_name) LIKE LOWER(:search) " +
           "OR LOWER(f.type) LIKE LOWER(:search)) " +
           "AND f.is_delete = false")
    Mono<Long> countBySearch(String search);
}
