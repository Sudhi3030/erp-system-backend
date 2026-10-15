package com.erp.system.persistence.repository;

import com.erp.system.persistence.entity.RolesEntity;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Repository
public interface RolesRepository extends R2dbcRepository<RolesEntity, UUID> {

    Mono<RolesEntity> findByRoleNameIgnoreCaseAndIsDeleteFalse(String roleName);

    Mono<Boolean> existsByRoleNameIgnoreCaseAndIsDeleteFalse(String roleName);
}
