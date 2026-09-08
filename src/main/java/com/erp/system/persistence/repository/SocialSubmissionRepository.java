package com.erp.system.persistence.repository;

import com.erp.system.payload.response.SocialSubmissionResponse;
import com.erp.system.persistence.entity.SocialSubmissionEntity;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface SocialSubmissionRepository extends R2dbcRepository<SocialSubmissionEntity, UUID> {

    @Query("SELECT ss.uuid as uuid, ss.doctor_id as doctorId, u.name as doctorName, " +
           "ss.submission_date as submissionDate, ss.content_type as contentType, " +
           "ss.title as title, ss.description as description, ss.content_caption as contentCaption, " +
           "ss.url_link as urlLink, ss.link_description as linkDescription, " +
           "ss.status as status, ss.rejection_reason as rejectionReason, " +
           "ss.reviewed_by as reviewedBy, ss.reviewed_at as reviewedAt, " +
           "ss.active as active, ss.created_at as createdAt, ss.modified_at as modifiedAt " +
           "FROM social_submission ss " +
           "JOIN doctor d ON ss.doctor_id = d.uuid " +
           "JOIN users u ON d.user_id = u.id " +
           "WHERE (:search IS NULL OR :search = '' OR LOWER(ss.title) LIKE LOWER(:search) OR LOWER(u.name) LIKE LOWER(:search) OR LOWER(ss.content_type) LIKE LOWER(:search)) " +
           "AND (:status IS NULL OR :status = '' OR LOWER(ss.status) = LOWER(:status)) " +
           "AND (:contentType IS NULL OR :contentType = '' OR LOWER(ss.content_type) = LOWER(:contentType)) " +
           "AND ss.is_delete = false " +
           "ORDER BY ss.submission_date DESC, ss.created_at DESC " +
           "LIMIT :limit OFFSET :offset")
    Flux<SocialSubmissionResponse> findAllBySearchAndPagination(String search, String status, String contentType, int limit, long offset);

    @Query("SELECT COUNT(*) " +
           "FROM social_submission ss " +
           "JOIN doctor d ON ss.doctor_id = d.uuid " +
           "JOIN users u ON d.user_id = u.id " +
           "WHERE (:search IS NULL OR :search = '' OR LOWER(ss.title) LIKE LOWER(:search) OR LOWER(u.name) LIKE LOWER(:search) OR LOWER(ss.content_type) LIKE LOWER(:search)) " +
           "AND (:status IS NULL OR :status = '' OR LOWER(ss.status) = LOWER(:status)) " +
           "AND (:contentType IS NULL OR :contentType = '' OR LOWER(ss.content_type) = LOWER(:contentType)) " +
           "AND ss.is_delete = false")
    Mono<Long> countBySearch(String search, String status, String contentType);

    @Query("SELECT ss.uuid as uuid, ss.doctor_id as doctorId, u.name as doctorName, " +
           "ss.submission_date as submissionDate, ss.content_type as contentType, " +
           "ss.title as title, ss.description as description, ss.content_caption as contentCaption, " +
           "ss.url_link as urlLink, ss.link_description as linkDescription, " +
           "ss.status as status, ss.rejection_reason as rejectionReason, " +
           "ss.reviewed_by as reviewedBy, ss.reviewed_at as reviewedAt, " +
           "ss.active as active, ss.created_at as createdAt, ss.modified_at as modifiedAt " +
           "FROM social_submission ss " +
           "JOIN doctor d ON ss.doctor_id = d.uuid " +
           "JOIN users u ON d.user_id = u.id " +
           "WHERE ss.uuid = :id AND ss.is_delete = false")
    Mono<SocialSubmissionResponse> findJoinedById(UUID id);

    @Query("SELECT ss.uuid as uuid, ss.doctor_id as doctorId, u.name as doctorName, " +
           "ss.submission_date as submissionDate, ss.content_type as contentType, " +
           "ss.title as title, ss.description as description, ss.content_caption as contentCaption, " +
           "ss.url_link as urlLink, ss.link_description as linkDescription, " +
           "ss.status as status, ss.rejection_reason as rejectionReason, " +
           "ss.reviewed_by as reviewedBy, ss.reviewed_at as reviewedAt, " +
           "ss.active as active, ss.created_at as createdAt, ss.modified_at as modifiedAt " +
           "FROM social_submission ss " +
           "JOIN doctor d ON ss.doctor_id = d.uuid " +
           "JOIN users u ON d.user_id = u.id " +
           "WHERE ss.doctor_id = :doctorId " +
           "AND (:search IS NULL OR :search = '' OR LOWER(ss.title) LIKE LOWER(:search) OR LOWER(ss.content_type) LIKE LOWER(:search)) " +
           "AND (:status IS NULL OR :status = '' OR LOWER(ss.status) = LOWER(:status)) " +
           "AND ss.is_delete = false " +
           "ORDER BY ss.submission_date DESC, ss.created_at DESC " +
           "LIMIT :limit OFFSET :offset")
    Flux<SocialSubmissionResponse> findByDoctorIdAndIsDeleteFalse(UUID doctorId, String search, String status, int limit, long offset);

    @Query("SELECT COUNT(*) " +
           "FROM social_submission ss " +
           "WHERE ss.doctor_id = :doctorId " +
           "AND (:search IS NULL OR :search = '' OR LOWER(ss.title) LIKE LOWER(:search) OR LOWER(ss.content_type) LIKE LOWER(:search)) " +
           "AND (:status IS NULL OR :status = '' OR LOWER(ss.status) = LOWER(:status)) " +
           "AND ss.is_delete = false")
    Mono<Long> countByDoctorId(UUID doctorId, String search, String status);
}
