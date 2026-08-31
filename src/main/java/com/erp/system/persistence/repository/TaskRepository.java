package com.erp.system.persistence.repository;

import com.erp.system.persistence.entity.TaskEntity;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Repository
public interface TaskRepository extends R2dbcRepository<TaskEntity, UUID> {

    @Query("SELECT * FROM tasks t " +
           "WHERE (:userId IS NULL OR t.user_id = :userId) " +
           "AND (:search IS NULL OR :search = '' " +
           "OR LOWER(t.task_description) LIKE LOWER(:search) " +
           "OR LOWER(t.priority) LIKE LOWER(:search) " +
           "OR LOWER(t.status) LIKE LOWER(:search)) " +
           "AND t.is_delete = false " +
           "ORDER BY t.task_date DESC, t.created_at DESC " +
           "LIMIT :limit OFFSET :offset")
    Flux<TaskEntity> findAllBySearchAndPagination(UUID userId, String search, int limit, long offset);

    @Query("SELECT COUNT(*) FROM tasks t " +
           "WHERE (:userId IS NULL OR t.user_id = :userId) " +
           "AND (:search IS NULL OR :search = '' " +
           "OR LOWER(t.task_description) LIKE LOWER(:search) " +
           "OR LOWER(t.priority) LIKE LOWER(:search) " +
           "OR LOWER(t.status) LIKE LOWER(:search)) " +
           "AND t.is_delete = false")
    Mono<Long> countBySearch(UUID userId, String search);
}
