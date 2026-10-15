package com.erp.system.persistence.repository;

import com.erp.system.payload.response.IncludedTherapyResponseDto;
import com.erp.system.persistence.entity.PackageTherapyEntity;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Repository
public interface PackageTherapyRepository extends R2dbcRepository<PackageTherapyEntity, UUID> {

    Flux<PackageTherapyEntity> findAllByPackageIdAndIsDeleteFalse(UUID packageId);

    Mono<Void> deleteAllByPackageId(UUID packageId);

    @Query("SELECT " +
           "m.therapy_id as therapyId, " +
           "t.name as therapyName, " +
           "t.duration as duration, " +
           "t.price as price, " +
           "m.quantity as quantity " +
           "FROM package_therapy m " +
           "JOIN therapy t ON m.therapy_id = t.uuid " +
           "WHERE m.package_id = :packageId AND m.is_delete = false")
    Flux<IncludedTherapyResponseDto> findIncludedTherapiesByPackageId(UUID packageId);
}
