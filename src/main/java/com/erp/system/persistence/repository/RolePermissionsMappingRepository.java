package com.erp.system.persistence.repository;

import com.erp.system.persistence.entity.RolePermissionMappingEntity;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Repository
public interface RolePermissionsMappingRepository extends R2dbcRepository<RolePermissionMappingEntity, UUID> {

    Flux<RolePermissionMappingEntity> findAllByRoleId(UUID roleId);

    Mono<Void> deleteAllByRoleId(UUID roleId);
}
