package com.erp.system.persistence.custom.repository;

import com.erp.system.common.util.ValidateUtil;
import com.erp.system.constants.EntityConstants;
import com.erp.system.payload.response.DailyReportResponse;
import com.erp.system.persistence.custom.builder.*;
import com.erp.system.persistence.custom.constants.JoinType;
import com.erp.system.persistence.custom.constants.LikeOperator;
import com.erp.system.persistence.entity.DailyReportEntity;
import com.erp.system.persistence.entity.DoctorEntity;
import com.erp.system.persistence.entity.UserEntity;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Component
@Slf4j
@NoArgsConstructor(force = true)
public class DailyReportCustomRepository {

    private final DatabaseClient databaseClient;

    public DailyReportCustomRepository(DatabaseClient databaseClient) {
        this.databaseClient = databaseClient;
    }

    public Mono<Page<DailyReportResponse>> getDailyReportList(LocalDate fromDate, LocalDate toDate, UUID doctorId, String search, int page, int size) {
        CriteriaBuilder cb = new CriteriaBuilder();
        Root<DailyReportEntity> dailyReportEntityRoot = cb.from(DailyReportEntity.class);
        Root<DoctorEntity> doctorEntityRoot = cb.join(DoctorEntity.class, dailyReportEntityRoot.get(EntityConstants.DOCTOR_ID), EntityConstants.UUID, JoinType.LEFT_OUTER_JOIN);
        Root<UserEntity> userEntityRoot = cb.join(UserEntity.class, doctorEntityRoot.get(EntityConstants.USER_ID), EntityConstants.ID, JoinType.LEFT_OUTER_JOIN);

        List<Predicate> predicates = new ArrayList<>();
        predicates.add(cb.equals(dailyReportEntityRoot.get(EntityConstants.IS_DELETE), false));

        if (fromDate != null) {
            predicates.add(cb.greaterThanEqual(dailyReportEntityRoot.get(EntityConstants.REPORT_DATE), fromDate));
        }

        if (toDate != null) {
            predicates.add(cb.lessThanEqual(dailyReportEntityRoot.get(EntityConstants.REPORT_DATE), toDate));
        }

        if (doctorId != null) {
            predicates.add(cb.equals(dailyReportEntityRoot.get(EntityConstants.DOCTOR_ID), doctorId));
        }

        Column doctorNameColumn = Column.builder()
                .columnName("COALESCE(" + doctorEntityRoot.get(EntityConstants.NAME).columnName() + ", " + userEntityRoot.get(EntityConstants.NAME).columnName() + ")")
                .alias("doctorName")
                .build();

        if (!ValidateUtil.isNullEmpty(search)) {
            String searchTerm = search.toLowerCase();

            predicates.add(
                    cb.or(
                            cb.like(cb.lower(dailyReportEntityRoot.get(EntityConstants.STATUS)), searchTerm, LikeOperator.ALL),
                            cb.like(cb.lower(dailyReportEntityRoot.get(EntityConstants.SUMMARY)), searchTerm, LikeOperator.ALL),
                            cb.like(cb.lower(doctorNameColumn), searchTerm, LikeOperator.ALL)
                    )
            );
        }

        boolean isPagination = size > 0;
        Pageable pageable = isPagination ? PageRequest.of(page, size) : Pageable.unpaged();

        return Flux.just(cb.customQueryBuilder())
                .doOnNext(customQuery -> customQuery.select(cb.multiSelect(
                        dailyReportEntityRoot.get(EntityConstants.UUID, "uuid"),
                        dailyReportEntityRoot.get(EntityConstants.REPORT_DATE, "reportDate"),
                        dailyReportEntityRoot.get(EntityConstants.DOCTOR_ID, "doctorId"),
                        doctorNameColumn,
                        dailyReportEntityRoot.get(EntityConstants.DOCTORS_SUBMITTED, "doctorsSubmitted"),
                        dailyReportEntityRoot.get(EntityConstants.TOTAL_PATIENTS, "totalPatients"),
                        dailyReportEntityRoot.get(EntityConstants.TOTAL_CONSULTATIONS, "totalConsultations"),
                        dailyReportEntityRoot.get(EntityConstants.TOTAL_THERAPIES, "totalTherapies"),
                        dailyReportEntityRoot.get(EntityConstants.TOTAL_FOLLOW_UPS, "totalFollowUps"),
                        dailyReportEntityRoot.get(EntityConstants.TOTAL_SOCIAL, "totalSocial"),
                        dailyReportEntityRoot.get(EntityConstants.TOTAL_BOX_CASH, "totalBoxCash"),
                        dailyReportEntityRoot.get(EntityConstants.STATUS, "status"),
                        dailyReportEntityRoot.get(EntityConstants.SUMMARY, "summary"),
                        dailyReportEntityRoot.get(EntityConstants.REVIEWED_BY, "reviewedBy"),
                        dailyReportEntityRoot.get(EntityConstants.REVIEWED_AT, "reviewedAt"),
                        dailyReportEntityRoot.get(EntityConstants.ACTIVE, "active"),
                        dailyReportEntityRoot.get(EntityConstants.CREATED_AT, "createdAt"),
                        dailyReportEntityRoot.get(EntityConstants.MODIFIED_AT, "modifiedAt")
                )))
                .doOnNext(customQuery -> customQuery.where(cb.and(predicates.toArray(Predicate[]::new))))
                .doOnNext(customQuery -> customQuery.orderBy(
                        cb.desc(dailyReportEntityRoot.get(EntityConstants.REPORT_DATE)),
                        cb.desc(dailyReportEntityRoot.get(EntityConstants.CREATED_AT))
                ))
                .doOnNext(customQuery -> {
                    if (isPagination) customQuery.limit(pageable.getPageSize()).offset(pageable.getOffset());
                }).map(CustomQuery::getQuery)
                .doOnNext(log::info)
                .map(databaseClient::sql)
                .flatMap(genericExecuteSpec -> genericExecuteSpec.mapProperties(DailyReportResponse.class).all())
                .collectList()
                .flatMap(reports -> Mono.just(cb.customQueryBuilder()
                                .select(cb.count(dailyReportEntityRoot.get(EntityConstants.UUID)))
                                .distinct(true))
                        .doOnNext(customQuery -> customQuery.where(cb.and(predicates.toArray(Predicate[]::new))))
                        .map(CustomQuery::getQuery)
                        .map(databaseClient::sql)
                        .flatMap(genericExecuteSpec -> genericExecuteSpec.map((row, metadata) -> row.get(0, Long.class)).one())
                        .defaultIfEmpty(0L)
                        .map(count -> new PageImpl<>(reports, pageable, count)));
    }
}
