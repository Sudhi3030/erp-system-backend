package com.erp.system.persistence.repository;

import com.erp.system.persistence.entity.ScreensEntity;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface ScreenRepository extends R2dbcRepository<ScreensEntity, UUID> {
}
