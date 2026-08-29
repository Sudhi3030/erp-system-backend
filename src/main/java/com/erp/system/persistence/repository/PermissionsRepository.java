package com.erp.system.persistence.repository;

import com.erp.system.persistence.entity.PermissionsEntity;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;

import java.util.UUID;

@Repository
public interface PermissionsRepository extends R2dbcRepository<PermissionsEntity, UUID> {

    Flux<PermissionsEntity> findAllByScreenId(UUID screenId);

    @Query("SELECT p.uuid as uuid, p.permission_name as permissionName, p.screen_id as screenId, p.description as description, p.role_id as roleId, p.active as active, p.is_delete as isDelete " +
           "FROM permissions p " +
           "JOIN role_permissions_mapping rpm ON p.uuid = rpm.permission_id " +
           "WHERE rpm.role_id = :roleId AND p.is_delete = false")
    Flux<PermissionsEntity> findAllByRoleId(@Param("roleId") UUID roleId);

    @Query("SELECT p.uuid as uuid, p.permission_name as permissionName, p.screen_id as screenId, p.description as description, p.role_id as roleId, p.active as active, p.is_delete as isDelete " +
           "FROM permissions p " +
           "JOIN role_permissions_mapping rpm ON p.uuid = rpm.permission_id " +
           "JOIN roles r ON rpm.role_id = r.uuid " +
           "JOIN users u ON LOWER(r.role_name) = LOWER(u.role) " +
           "WHERE u.id = :userId AND p.is_delete = false")
    Flux<PermissionsEntity> findAllByUserId(@Param("userId") UUID userId);
}
