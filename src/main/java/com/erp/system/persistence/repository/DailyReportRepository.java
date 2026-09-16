package com.erp.system.persistence.repository;

import com.erp.system.persistence.entity.DailyReportEntity;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.util.UUID;

@Repository
public interface DailyReportRepository extends R2dbcRepository<DailyReportEntity, UUID> {

    Flux<DailyReportEntity> findAllByReportDateAndIsDeleteFalse(LocalDate reportDate);

    Mono<DailyReportEntity> findByReportDateAndDoctorIdAndIsDeleteFalse(LocalDate reportDate, UUID doctorId);
}
