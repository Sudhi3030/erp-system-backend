package com.erp.system.persistence.repository;

import com.erp.system.persistence.entity.MedicineCategoryEntity;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Repository
public interface MedicineCategoryRepository extends R2dbcRepository<MedicineCategoryEntity, UUID> {
    Flux<MedicineCategoryEntity> findByIsDeleteFalseOrderByNameAsc();
    Mono<MedicineCategoryEntity> findByNameIgnoreCaseAndIsDeleteFalse(String name);
    Mono<Boolean> existsByNameIgnoreCaseAndIsDeleteFalse(String name);
}

