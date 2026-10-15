package com.erp.system.persistence.repository;

import com.erp.system.persistence.entity.PayrollEntity;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Repository
public interface PayrollRepository extends R2dbcRepository<PayrollEntity, UUID> {

    Mono<PayrollEntity> findByDoctorIdAndPeriodAndIsDeleteFalse(UUID doctorId, String period);

    Flux<PayrollEntity> findAllByPeriodAndIsDeleteFalse(String period);
}
