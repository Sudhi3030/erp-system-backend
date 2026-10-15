package com.erp.system.persistence.custom.repository;

import com.erp.system.common.util.ValidateUtil;
import com.erp.system.constants.EntityConstants;
import com.erp.system.payload.request.BaseRequest;
import com.erp.system.payload.response.AppointmentResponse;
import com.erp.system.persistence.custom.builder.*;
import com.erp.system.persistence.custom.constants.JoinType;
import com.erp.system.persistence.custom.constants.LikeOperator;
import com.erp.system.persistence.entity.AppointmentEntity;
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

@Component
@Slf4j
public class AppointmentCustomRepository {

    private final DatabaseClient databaseClient;

    public AppointmentCustomRepository(DatabaseClient databaseClient) {
        this.databaseClient = databaseClient;
    }

    public Mono<Page<AppointmentResponse>> getAppointmentList(BaseRequest baseRequest) {
        CriteriaBuilder cb = new CriteriaBuilder();
        Root<AppointmentEntity> appointmentEntityRoot = cb.from(AppointmentEntity.class);
        Root<PatientEntity> patientEntityRoot = cb.join(PatientEntity.class, appointmentEntityRoot.get(EntityConstants.PATIENT_ID), EntityConstants.UUID, JoinType.LEFT_OUTER_JOIN);
        Root<DoctorEntity> doctorEntityRoot = cb.join(DoctorEntity.class, appointmentEntityRoot.get(EntityConstants.DOCTOR_ID), EntityConstants.UUID, JoinType.LEFT_OUTER_JOIN);
        Root<UserEntity> userEntityRoot = cb.join(UserEntity.class, doctorEntityRoot.get(EntityConstants.USER_ID), EntityConstants.ID, JoinType.LEFT_OUTER_JOIN);

        List<Predicate> predicates = new ArrayList<>();
        predicates.add(cb.equals(appointmentEntityRoot.get(EntityConstants.IS_DELETE), false));

        if (baseRequest.getUuid() != null) {
            predicates.add(cb.equals(appointmentEntityRoot.get(EntityConstants.UUID), baseRequest.getUuid()));
        }

        if (baseRequest.getUserId() != null) {
            predicates.add(cb.equals(appointmentEntityRoot.get(EntityConstants.DOCTOR_ID), baseRequest.getUserId()));
        }

        Column doctorNameColumn = Column.builder()
                .columnName("COALESCE(" + doctorEntityRoot.get(EntityConstants.NAME).columnName() + ", " + userEntityRoot.get(EntityConstants.NAME).columnName() + ")")
                .alias("doctorName")
                .build();

        if (!ValidateUtil.isNullEmpty(baseRequest.getSearchKey())) {
            String searchTerm = baseRequest.getSearchKey().toLowerCase();

            predicates.add(
                    cb.or(
                            cb.like(cb.lower(patientEntityRoot.get(EntityConstants.NAME)), searchTerm, LikeOperator.ALL),
                            cb.like(cb.lower(Column.builder().columnName("COALESCE(" + doctorEntityRoot.get(EntityConstants.NAME).columnName() + ", " + userEntityRoot.get(EntityConstants.NAME).columnName() + ")").build()), searchTerm, LikeOperator.ALL),
                            cb.castAsStringAndSearch(cb.lower(appointmentEntityRoot.get(EntityConstants.STATUS)), searchTerm, LikeOperator.ALL)
                    )
            );
        }

        boolean isPagination = baseRequest.getPageSize() > 0;
        Pageable pageable = isPagination ? PageRequest.of(baseRequest.getPageNo(), baseRequest.getPageSize())
                : Pageable.unpaged();

        return Flux.just(cb.customQueryBuilder())
                .doOnNext(customQuery -> customQuery.select(cb.multiSelect(
                        appointmentEntityRoot.get(EntityConstants.UUID, "uuid"),
                        appointmentEntityRoot.get(EntityConstants.PATIENT_ID, "patientId"),
                        patientEntityRoot.get(EntityConstants.NAME, "patientName"),
                        appointmentEntityRoot.get(EntityConstants.DOCTOR_ID, "doctorId"),
                        doctorNameColumn,
                        appointmentEntityRoot.get(EntityConstants.APPOINTMENT_DATE, "appointmentDate"),
                        appointmentEntityRoot.get(EntityConstants.APPOINTMENT_TIME, "appointmentTime"),
                        appointmentEntityRoot.get(EntityConstants.STATUS, "status"),
                        appointmentEntityRoot.get(EntityConstants.CANCEL_REASON, "cancelReason"),
                        appointmentEntityRoot.get(EntityConstants.DELETE_REASON, "deleteReason"),
                        doctorEntityRoot.get(EntityConstants.FEES, "fees"),
                        appointmentEntityRoot.get(EntityConstants.ACTIVE, "active"),
                        appointmentEntityRoot.get(EntityConstants.CREATED_AT, "createdAt"),
                        appointmentEntityRoot.get(EntityConstants.MODIFIED_AT, "modifiedAt")
                )))
                .doOnNext(customQuery -> customQuery.where(cb.and(predicates.toArray(Predicate[]::new))))
                .doOnNext(customQuery -> customQuery.orderBy(
                        cb.desc(appointmentEntityRoot.get(EntityConstants.APPOINTMENT_DATE)),
                        cb.desc(appointmentEntityRoot.get(EntityConstants.APPOINTMENT_TIME))
                ))
                .doOnNext(customQuery -> {
                    if (isPagination) customQuery.limit(pageable.getPageSize()).offset(pageable.getOffset());
                }).map(CustomQuery::getQuery)
                .doOnNext(log::info)
                .map(databaseClient::sql)
                .flatMap(genericExecuteSpec -> genericExecuteSpec.mapProperties(AppointmentResponse.class).all())
                .collectList()
                .flatMap(tasks -> Mono.just(cb.customQueryBuilder()
                                .select(cb.count(appointmentEntityRoot.get(EntityConstants.UUID)))
                                .distinct(true))
                        .doOnNext(customQuery -> customQuery.where(cb.and(predicates.toArray(Predicate[]::new))))
                        .map(CustomQuery::getQuery)
                        .map(databaseClient::sql)
                        .flatMap(genericExecuteSpec -> genericExecuteSpec.map((row, metadata) -> row.get(0, Long.class)).one())
                        .defaultIfEmpty(0L)
                        .map(count -> new PageImpl<>(tasks, pageable, count)));
    }
}
