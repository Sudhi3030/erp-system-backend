package com.erp.system.persistence.custom.repository;

import com.erp.system.common.util.ValidateUtil;
import com.erp.system.constants.EntityConstants;
import com.erp.system.payload.response.TherapyAssignmentResponse;
import com.erp.system.persistence.custom.builder.*;
import com.erp.system.persistence.custom.constants.JoinType;
import com.erp.system.persistence.custom.constants.LikeOperator;
import com.erp.system.persistence.entity.MedicineEntity;
import com.erp.system.persistence.entity.PackageEntity;
import com.erp.system.persistence.entity.PatientEntity;
import com.erp.system.persistence.entity.TherapyAssignmentEntity;
import com.erp.system.persistence.entity.TherapyEntity;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Component
@Slf4j
public class TherapyAssignmentCustomRepository {

    private final DatabaseClient databaseClient;

    public TherapyAssignmentCustomRepository(DatabaseClient databaseClient) {
        this.databaseClient = databaseClient;
    }

    public Mono<Page<TherapyAssignmentResponse>> getAssignmentList(UUID patientId, String search, int page, int size) {
        return getAssignmentList(patientId, search, null, page, size);
    }

    public Mono<Page<TherapyAssignmentResponse>> getAssignmentList(UUID patientId, String search, UUID userId, int page, int size) {
        CriteriaBuilder cb = new CriteriaBuilder();
        Root<TherapyAssignmentEntity> therapyAssignmentRoot = cb.from(TherapyAssignmentEntity.class);
        Root<PatientEntity> patientEntityRoot = cb.join(PatientEntity.class, therapyAssignmentRoot.get(EntityConstants.PATIENT_ID), EntityConstants.UUID, JoinType.LEFT_OUTER_JOIN);
        Root<TherapyEntity> therapyEntityRoot = cb.join(TherapyEntity.class, therapyAssignmentRoot.get(EntityConstants.THERAPY_ID), EntityConstants.UUID, JoinType.LEFT_OUTER_JOIN);
        Root<PackageEntity> packageEntityRoot = cb.join(PackageEntity.class, therapyAssignmentRoot.get(EntityConstants.PACKAGE_ID), EntityConstants.UUID, JoinType.LEFT_OUTER_JOIN);
        Root<MedicineEntity> medicineEntityRoot = cb.join(MedicineEntity.class, therapyAssignmentRoot.get(EntityConstants.MEDICINE_ID), EntityConstants.UUID, JoinType.LEFT_OUTER_JOIN);

        List<Predicate> predicates = new ArrayList<>();
        predicates.add(cb.equals(therapyAssignmentRoot.get(EntityConstants.IS_DELETE), false));

        if (patientId != null) {
            predicates.add(cb.equals(therapyAssignmentRoot.get(EntityConstants.PATIENT_ID), patientId));
        }

        if (userId != null) {
            predicates.add(cb.equals(therapyAssignmentRoot.get(EntityConstants.USER_ID), userId));
        }

        if (!ValidateUtil.isNullEmpty(search)) {
            String searchTerm = search.toLowerCase();

            predicates.add(
                    cb.or(
                            cb.like(cb.lower(patientEntityRoot.get(EntityConstants.NAME)), searchTerm, LikeOperator.ALL),
                            cb.like(cb.lower(therapyEntityRoot.get(EntityConstants.NAME)), searchTerm, LikeOperator.ALL),
                            cb.like(cb.lower(packageEntityRoot.get(EntityConstants.PACKAGE_NAME)), searchTerm, LikeOperator.ALL),
                            cb.like(cb.lower(medicineEntityRoot.get(EntityConstants.MEDICINE_NAME)), searchTerm, LikeOperator.ALL),
                            cb.like(cb.lower(therapyAssignmentRoot.get(EntityConstants.ASSIGNMENT_TYPE)), searchTerm, LikeOperator.ALL),
                            cb.like(cb.lower(therapyAssignmentRoot.get(EntityConstants.STATUS)), searchTerm, LikeOperator.ALL)
                    )
            );
        }

        boolean isPagination = size > 0;
        Pageable pageable = isPagination ? PageRequest.of(page, size) : Pageable.unpaged();

        return Flux.just(cb.customQueryBuilder())
                .doOnNext(customQuery -> customQuery.select(cb.multiSelect(
                        therapyAssignmentRoot.get(EntityConstants.UUID, "uuid"),
                        therapyAssignmentRoot.get(EntityConstants.PATIENT_ID, "patientId"),
                        patientEntityRoot.get(EntityConstants.NAME, "patientName"),
                        therapyAssignmentRoot.get(EntityConstants.ASSIGNMENT_TYPE, "assignmentType"),
                        therapyAssignmentRoot.get(EntityConstants.THERAPY_ID, "therapyId"),
                        therapyEntityRoot.get(EntityConstants.NAME, "therapyName"),
                        therapyAssignmentRoot.get(EntityConstants.PACKAGE_ID, "packageId"),
                        packageEntityRoot.get(EntityConstants.PACKAGE_NAME, "packageName"),
                        therapyAssignmentRoot.get(EntityConstants.MEDICINE_ID, "medicineId"),
                        medicineEntityRoot.get(EntityConstants.MEDICINE_NAME, "medicineName"),
                        therapyAssignmentRoot.get(EntityConstants.MEDICINE_QUANTITY, "medicineQuantity"),
                        therapyAssignmentRoot.get(EntityConstants.MEDICINE_PRICE, "medicinePrice"),
                        therapyAssignmentRoot.get(EntityConstants.DOCTOR_FEES, "doctorFees"),
                        therapyAssignmentRoot.get(EntityConstants.ASSIGNED_DATE, "assignedDate"),
                        therapyAssignmentRoot.get(EntityConstants.ASSIGNED_TIME, "assignedTime"),
                        therapyAssignmentRoot.get(EntityConstants.USER_ID, "userId"),
                        therapyAssignmentRoot.get(EntityConstants.STATUS, "status"),
                        therapyAssignmentRoot.get(EntityConstants.ACTIVE, "active"),
                        therapyAssignmentRoot.get(EntityConstants.CREATED_AT, "createdAt")
                )))
                .doOnNext(customQuery -> customQuery.where(cb.and(predicates.toArray(Predicate[]::new))))
                .doOnNext(customQuery -> customQuery.orderBy(
                        cb.desc(therapyAssignmentRoot.get(EntityConstants.ASSIGNED_DATE)),
                        cb.desc(therapyAssignmentRoot.get(EntityConstants.CREATED_AT))
                ))
                .doOnNext(customQuery -> {
                    if (isPagination) customQuery.limit(pageable.getPageSize()).offset(pageable.getOffset());
                }).map(CustomQuery::getQuery)
                .doOnNext(log::info)
                .map(databaseClient::sql)
                .flatMap(genericExecuteSpec -> genericExecuteSpec.mapProperties(TherapyAssignmentResponse.class).all())
                .collectList()
                .flatMap(assignments -> Mono.just(cb.customQueryBuilder()
                                .select(cb.count(therapyAssignmentRoot.get(EntityConstants.UUID)))
                                .distinct(true))
                        .doOnNext(customQuery -> customQuery.where(cb.and(predicates.toArray(Predicate[]::new))))
                        .map(CustomQuery::getQuery)
                        .map(databaseClient::sql)
                        .flatMap(genericExecuteSpec -> genericExecuteSpec.map((row, metadata) -> row.get(0, Long.class)).one())
                        .defaultIfEmpty(0L)
                        .map(count -> new PageImpl<>(assignments, pageable, count)));
    }
}
