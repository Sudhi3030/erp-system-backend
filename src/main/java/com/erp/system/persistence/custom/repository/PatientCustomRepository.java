package com.erp.system.persistence.custom.repository;

import com.erp.system.common.util.ValidateUtil;
import com.erp.system.constants.EntityConstants;
import com.erp.system.payload.request.BaseRequest;
import com.erp.system.payload.response.PatientResponse;
import com.erp.system.persistence.custom.builder.*;
import com.erp.system.persistence.custom.constants.JoinType;
import com.erp.system.persistence.custom.constants.LikeOperator;
import com.erp.system.persistence.entity.DoctorEntity;
import com.erp.system.persistence.entity.PatientEntity;
import com.erp.system.persistence.entity.UserEntity;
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
public class PatientCustomRepository {

    private final DatabaseClient databaseClient;

    public PatientCustomRepository(DatabaseClient databaseClient) {
        this.databaseClient = databaseClient;
    }

    public Mono<Page<PatientResponse>> getPatientList(BaseRequest baseRequest, UUID doctorId) {
        CriteriaBuilder cb = new CriteriaBuilder();
        Root<PatientEntity> patientEntityRoot = cb.from(PatientEntity.class);
        Root<UserEntity> userEntityRoot = cb.join(UserEntity.class, patientEntityRoot.get(EntityConstants.USER_ID), EntityConstants.ID, JoinType.LEFT_OUTER_JOIN);
        Root<DoctorEntity> doctorEntityRoot = cb.join(DoctorEntity.class, patientEntityRoot.get(EntityConstants.ASSIGNED_DOCTOR), EntityConstants.UUID, JoinType.LEFT_OUTER_JOIN);
        Root<UserEntity> doctorUserEntityRoot = cb.join(UserEntity.class, doctorEntityRoot.get(EntityConstants.USER_ID), EntityConstants.ID, JoinType.LEFT_OUTER_JOIN);

        List<Predicate> predicates = new ArrayList<>();
        predicates.add(cb.equals(patientEntityRoot.get(EntityConstants.IS_DELETE), false));

        if(!ValidateUtil.isNullEmpty(baseRequest.getUserId())) {
            predicates.add(cb.equals(userEntityRoot.get(EntityConstants.ID), baseRequest.getUserId()));
        }

        Column doctorNameColumn = Column.builder()
                .columnName("COALESCE(" + doctorEntityRoot.get(EntityConstants.NAME).columnName() + ", " + doctorUserEntityRoot.get(EntityConstants.NAME).columnName() + ")")
                .alias("doctorName")
                .build();

        if (!ValidateUtil.isNullEmpty(baseRequest.getSearchKey())) {
            String searchTerm = baseRequest.getSearchKey().toLowerCase();

            predicates.add(
                    cb.or(
                            cb.like(cb.lower(patientEntityRoot.get(EntityConstants.NAME)), searchTerm, LikeOperator.ALL),
                            cb.like(cb.lower(patientEntityRoot.get(EntityConstants.PHONE_NUMBER)), searchTerm, LikeOperator.ALL),
                            cb.like(cb.lower(patientEntityRoot.get(EntityConstants.EMAIL)), searchTerm, LikeOperator.ALL),
                            cb.like(cb.lower(patientEntityRoot.get(EntityConstants.PATIENT_ID)), searchTerm, LikeOperator.ALL),
                            cb.like(cb.lower(patientEntityRoot.get(EntityConstants.ID_NUMBER)), searchTerm, LikeOperator.ALL)
                    )
            );
        }

        if (doctorId != null) {
            predicates.add(cb.equals(patientEntityRoot.get(EntityConstants.ASSIGNED_DOCTOR), doctorId));
        }

        boolean isPagination = baseRequest.getPageSize() > 0;
        Pageable pageable = isPagination ? PageRequest.of(baseRequest.getPageNo(), baseRequest.getPageSize()) : Pageable.unpaged();

        return Flux.just(cb.customQueryBuilder())
                .doOnNext(customQuery -> customQuery.select(cb.multiSelect(
                        patientEntityRoot.get(EntityConstants.UUID, "uuid"),
                        patientEntityRoot.get(EntityConstants.PATIENT_ID, "patientId"),
                        patientEntityRoot.get(EntityConstants.ID_NUMBER, "idNumber"),
                        patientEntityRoot.get(EntityConstants.REGISTRATION_DATE, "registrationDate"),
                        patientEntityRoot.get(EntityConstants.NAME, "name"),
                        patientEntityRoot.get(EntityConstants.EMAIL, "email"),
                        patientEntityRoot.get(EntityConstants.PHONE_NUMBER, "phoneNumber"),
                        patientEntityRoot.get(EntityConstants.DATE_OF_BIRTH, "dateOfBirth"),
                        patientEntityRoot.get(EntityConstants.AGE, "age"),
                        patientEntityRoot.get(EntityConstants.GENDER, "gender"),
                        patientEntityRoot.get(EntityConstants.OCCUPATION, "occupation"),
                        patientEntityRoot.get(EntityConstants.ADDRESS, "address"),
                        patientEntityRoot.get(EntityConstants.LEAD_SOURCE, "leadSource"),
                        patientEntityRoot.get(EntityConstants.ASSIGNED_DOCTOR, "assignedDoctor"),
                        doctorNameColumn,
                        patientEntityRoot.get(EntityConstants.ACTIVE, "active"),
                        patientEntityRoot.get(EntityConstants.CREATED_AT, "createdAt"),
                        patientEntityRoot.get(EntityConstants.MODIFIED_AT, "modifiedAt"),
                        patientEntityRoot.get(EntityConstants.REASONS, "reasons"),
                        patientEntityRoot.get(EntityConstants.NUMBER_OF_SESSIONS, "numberOfSessions"),
                        patientEntityRoot.get(EntityConstants.FOLLOW_UP_INTERVAL, "followUpInterval")
                )))
                .doOnNext(customQuery -> customQuery.where(cb.and(predicates.toArray(Predicate[]::new))))
                .doOnNext(customQuery -> customQuery.orderBy(
                        cb.desc(patientEntityRoot.get(EntityConstants.CREATED_AT)),
                        cb.desc(patientEntityRoot.get(EntityConstants.ID_NUMBER))
                ))
                .doOnNext(customQuery -> {
                    if (isPagination) customQuery.limit(pageable.getPageSize()).offset(pageable.getOffset());
                }).map(CustomQuery::getQuery)
                .doOnNext(log::info)
                .map(databaseClient::sql)
                .flatMap(genericExecuteSpec -> genericExecuteSpec.mapProperties(PatientResponse.class).all())
                .collectList()
                .flatMap(tasks -> Mono.just(cb.customQueryBuilder()
                                .select(cb.count(patientEntityRoot.get(EntityConstants.UUID)))
                                .distinct(true))
                        .doOnNext(customQuery -> customQuery.where(cb.and(predicates.toArray(Predicate[]::new))))
                        .map(CustomQuery::getQuery)
                        .map(databaseClient::sql)
                        .flatMap(genericExecuteSpec -> genericExecuteSpec.map((row, metadata) -> row.get(0, Long.class)).one())
                        .defaultIfEmpty(0L)
                        .map(count -> new PageImpl<>(tasks, pageable, count)));
    }
}
