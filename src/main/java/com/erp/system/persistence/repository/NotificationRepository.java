package com.erp.system.persistence.repository;

import com.erp.system.persistence.entity.NotificationEntity;
import org.springframework.data.r2dbc.repository.Modifying;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Repository
public interface NotificationRepository extends R2dbcRepository<NotificationEntity, UUID> {

    @Query("SELECT * FROM notifications n " +
           "WHERE (:userId IS NULL OR n.user_id = :userId OR n.user_id IS NULL) " +
           "AND (:unreadOnly = false OR n.is_read = false) " +
           "AND n.is_delete = false " +
           "ORDER BY n.created_at DESC " +
           "LIMIT :limit OFFSET :offset")
    Flux<NotificationEntity> findAllByPagination(UUID userId, boolean unreadOnly, int limit, long offset);

    @Query("SELECT COUNT(*) FROM notifications n " +
           "WHERE (:userId IS NULL OR n.user_id = :userId OR n.user_id IS NULL) " +
           "AND (:unreadOnly = false OR n.is_read = false) " +
           "AND n.is_delete = false")
    Mono<Long> countByPagination(UUID userId, boolean unreadOnly);

    @Query("SELECT COUNT(*) FROM notifications n " +
           "WHERE (:userId IS NULL OR n.user_id = :userId OR n.user_id IS NULL) " +
           "AND n.is_read = false " +
           "AND n.is_delete = false")
    Mono<Long> countUnread(UUID userId);

    @Query("SELECT COUNT(*) > 0 FROM notifications n " +
           "WHERE n.reference_id = :referenceId " +
           "AND n.type = :type " +
           "AND n.due_date = :dueDate " +
           "AND n.is_delete = false")
    Mono<Boolean> existsByReferenceAndDueDate(UUID referenceId, String type, LocalDate dueDate);

    @Modifying
    @Query("UPDATE notifications SET is_read = true, modified_at = :modifiedAt " +
           "WHERE (:userId IS NULL OR user_id = :userId OR user_id IS NULL) " +
           "AND is_read = false AND is_delete = false")
    Mono<Integer> markAllAsRead(UUID userId, LocalDateTime modifiedAt);
}
