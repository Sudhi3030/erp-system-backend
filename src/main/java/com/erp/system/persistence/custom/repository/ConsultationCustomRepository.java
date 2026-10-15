package com.erp.system.persistence.custom.repository;

import com.erp.system.common.util.ValidateUtil;
import com.erp.system.constants.EntityConstants;
import com.erp.system.payload.response.ConsultationResponse;
import com.erp.system.persistence.custom.builder.*;
import com.erp.system.persistence.custom.constants.JoinType;
import com.erp.system.persistence.custom.constants.LikeOperator;
import com.erp.system.persistence.entity.ConsultationEntity;
import com.erp.system.persistence.entity.PatientEntity;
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
public class ConsultationCustomRepository {

    private final DatabaseClient databaseClient;

    public ConsultationCustomRepository(DatabaseClient databaseClient) {
        this.databaseClient = databaseClient;
    }

    public Mono<Page<ConsultationResponse>> getConsultationList(UUID patientId, UUID doctorId, String search, int page, int size) {
        CriteriaBuilder cb = new CriteriaBuilder();
        Root<ConsultationEntity> consultationEntityRoot = cb.from(ConsultationEntity.class);
        Root<PatientEntity> patientEntityRoot = cb.join(PatientEntity.class, consultationEntityRoot.get(EntityConstants.PATIENT_ID), EntityConstants.UUID, JoinType.LEFT_OUTER_JOIN);

        List<Predicate> predicates = new ArrayList<>();
        predicates.add(cb.equals(consultationEntityRoot.get(EntityConstants.IS_DELETE), false));

        if (patientId != null) {
            predicates.add(cb.equals(consultationEntityRoot.get(EntityConstants.PATIENT_ID), patientId));
        }

        if (doctorId != null) {
            predicates.add(cb.equals(consultationEntityRoot.get(EntityConstants.DOCTOR_ID), doctorId));
        }

        if (!ValidateUtil.isNullEmpty(search)) {
            String searchTerm = search.toLowerCase();

            predicates.add(
                    cb.or(
                            cb.like(cb.lower(consultationEntityRoot.get(EntityConstants.CHIEF_COMPLAINT)), searchTerm, LikeOperator.ALL),
                            cb.like(cb.lower(consultationEntityRoot.get(EntityConstants.DIAGNOSIS)), searchTerm, LikeOperator.ALL),
                            cb.like(cb.lower(consultationEntityRoot.get(EntityConstants.TREATMENT_PLAN)), searchTerm, LikeOperator.ALL),
                            cb.like(cb.lower(patientEntityRoot.get(EntityConstants.NAME)), searchTerm, LikeOperator.ALL)
                    )
            );
        }

        boolean isPagination = size > 0;
        Pageable pageable = isPagination ? PageRequest.of(page, size) : Pageable.unpaged();

        return Flux.just(cb.customQueryBuilder())
                .doOnNext(customQuery -> customQuery.select(cb.multiSelect(
                        consultationEntityRoot.get(EntityConstants.UUID, "uuid"),
                        consultationEntityRoot.get(EntityConstants.PATIENT_ID, "patientId"),
                        patientEntityRoot.get(EntityConstants.NAME, "patientName"),
                        consultationEntityRoot.get(EntityConstants.DOCTOR_ID, "doctorId"),
                        consultationEntityRoot.get(EntityConstants.CHIEF_COMPLAINT, "chiefComplaint"),
                        consultationEntityRoot.get(EntityConstants.HPI, "hpi"),
                        consultationEntityRoot.get(EntityConstants.OBSERVATIONS, "observations"),
                        consultationEntityRoot.get(EntityConstants.DIAGNOSIS, "diagnosis"),
                        consultationEntityRoot.get(EntityConstants.TREATMENT_PLAN, "treatmentPlan"),
                        consultationEntityRoot.get(EntityConstants.FOLLOW_UP_NEEDED, "followUpNeeded"),
                        consultationEntityRoot.get(EntityConstants.FOLLOW_UP_DATE, "followUpDate"),
                        consultationEntityRoot.get(EntityConstants.FOLLOW_UP_TYPE, "followUpType"),
                        consultationEntityRoot.get(EntityConstants.PRIORITY, "priority"),
                        consultationEntityRoot.get(EntityConstants.FOLLOW_UP_NOTES, "followUpNotes"),
                        consultationEntityRoot.get(EntityConstants.STATUS, "status"),
                        consultationEntityRoot.get(EntityConstants.ACTIVE, "active"),
                        consultationEntityRoot.get(EntityConstants.CREATED_AT, "createdAt"),
                        consultationEntityRoot.get(EntityConstants.MODIFIED_AT, "modifiedAt")
                )))
                .doOnNext(customQuery -> customQuery.where(cb.and(predicates.toArray(Predicate[]::new))))
                .doOnNext(customQuery -> customQuery.orderBy(
                        cb.desc(consultationEntityRoot.get(EntityConstants.CREATED_AT))
                ))
                .doOnNext(customQuery -> {
                    if (isPagination) customQuery.limit(pageable.getPageSize()).offset(pageable.getOffset());
                }).map(CustomQuery::getQuery)
                .doOnNext(log::info)
                .map(databaseClient::sql)
                .flatMap(genericExecuteSpec -> genericExecuteSpec.mapProperties(ConsultationResponse.class).all())
                .collectList()
                .flatMap(tasks -> Mono.just(cb.customQueryBuilder()
                                .select(cb.count(consultationEntityRoot.get(EntityConstants.UUID)))
                                .distinct(true))
                        .doOnNext(customQuery -> customQuery.where(cb.and(predicates.toArray(Predicate[]::new))))
                        .map(CustomQuery::getQuery)
                        .map(databaseClient::sql)
                        .flatMap(genericExecuteSpec -> genericExecuteSpec.map((row, metadata) -> row.get(0, Long.class)).one())
                        .defaultIfEmpty(0L)
                        .map(count -> new PageImpl<>(tasks, pageable, count)));
    }
}
