package com.erp.system.persistence.repository;

import com.erp.system.persistence.entity.PackageEntity;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Repository
public interface PackageRepository extends R2dbcRepository<PackageEntity, UUID> {

    Mono<Boolean> existsByPackageNameIgnoreCaseAndIsDeleteFalse(String packageName);

    Mono<Boolean> existsByPackageNameIgnoreCaseAndUuidNotAndIsDeleteFalse(String packageName, UUID uuid);

    @Query("SELECT * FROM package p " +
           "WHERE (:search IS NULL OR :search = '' " +
           "OR LOWER(p.package_name) LIKE LOWER(:search)) " +
           "AND p.is_delete = false " +
           "ORDER BY p.package_name ASC " +
           "LIMIT :limit OFFSET :offset")
    Flux<PackageEntity> findAllBySearchAndPagination(String search, int limit, long offset);

    @Query("SELECT COUNT(*) FROM package p " +
           "WHERE (:search IS NULL OR :search = '' " +
           "OR LOWER(p.package_name) LIKE LOWER(:search)) " +
           "AND p.is_delete = false")
    Mono<Long> countBySearch(String search);
}
