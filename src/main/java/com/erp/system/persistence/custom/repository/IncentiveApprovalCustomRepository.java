package com.erp.system.persistence.custom.repository;

import com.erp.system.common.util.ValidateUtil;
import com.erp.system.constants.EntityConstants;
import com.erp.system.payload.response.IncentiveApprovalResponse;
import com.erp.system.persistence.custom.builder.*;
import com.erp.system.persistence.custom.constants.JoinType;
import com.erp.system.persistence.custom.constants.LikeOperator;
import com.erp.system.persistence.entity.DoctorEntity;
import com.erp.system.persistence.entity.IncentiveApprovalEntity;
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

import java.util.ArrayList;
import java.util.List;

@Component
@Slf4j
@NoArgsConstructor(force = true)
public class IncentiveApprovalCustomRepository {

    private final DatabaseClient databaseClient;

    public IncentiveApprovalCustomRepository(DatabaseClient databaseClient) {
        this.databaseClient = databaseClient;
    }

    public Mono<Page<IncentiveApprovalResponse>> getIncentiveApprovalList(String search, String status, String period, int page, int size) {
        CriteriaBuilder cb = new CriteriaBuilder();
        Root<IncentiveApprovalEntity> incentiveApprovalEntityRoot = cb.from(IncentiveApprovalEntity.class);
        Root<DoctorEntity> doctorEntityRoot = cb.join(DoctorEntity.class, incentiveApprovalEntityRoot.get(EntityConstants.DOCTOR_ID), EntityConstants.UUID, JoinType.LEFT_OUTER_JOIN);
        Root<UserEntity> userEntityRoot = cb.join(UserEntity.class, doctorEntityRoot.get(EntityConstants.USER_ID), EntityConstants.ID, JoinType.LEFT_OUTER_JOIN);

        List<Predicate> predicates = new ArrayList<>();
        predicates.add(cb.equals(incentiveApprovalEntityRoot.get(EntityConstants.IS_DELETE), false));

        Column doctorNameColumn = Column.builder()
                .columnName("COALESCE(" + doctorEntityRoot.get(EntityConstants.NAME).columnName() + ", " + userEntityRoot.get(EntityConstants.NAME).columnName() + ")")
                .alias("doctorName")
                .build();

        if (!ValidateUtil.isNullEmpty(search)) {
            String searchTerm = search.toLowerCase();

            predicates.add(
                    cb.like(cb.lower(Column.builder().columnName("COALESCE(" + doctorEntityRoot.get(EntityConstants.NAME).columnName() + ", " + userEntityRoot.get(EntityConstants.NAME).columnName() + ")").build()), searchTerm, LikeOperator.ALL)
            );
        }

        if (!ValidateUtil.isNullEmpty(status)) {
            predicates.add(cb.equals(incentiveApprovalEntityRoot.get(EntityConstants.STATUS), status.trim().toUpperCase()));
        }

        if (!ValidateUtil.isNullEmpty(period)) {
            predicates.add(cb.equals(incentiveApprovalEntityRoot.get(EntityConstants.PERIOD), period.trim()));
        }

        boolean isPagination = size > 0;
        Pageable pageable = isPagination ? PageRequest.of(page, size) : Pageable.unpaged();

        return Flux.just(cb.customQueryBuilder())
                .doOnNext(customQuery -> customQuery.select(cb.multiSelect(
                        incentiveApprovalEntityRoot.get(EntityConstants.UUID, "uuid"),
                        incentiveApprovalEntityRoot.get(EntityConstants.DOCTOR_ID, "doctorId"),
                        doctorNameColumn,
                        incentiveApprovalEntityRoot.get(EntityConstants.PERIOD, "period"),
                        incentiveApprovalEntityRoot.get(EntityConstants.TOTAL_REVENUE, "totalRevenue"),
                        incentiveApprovalEntityRoot.get(EntityConstants.TARGET_AMOUNT, "targetAmount"),
                        incentiveApprovalEntityRoot.get(EntityConstants.INCENTIVE_PERCENTAGE, "incentivePercentage"),
                        incentiveApprovalEntityRoot.get(EntityConstants.CALCULATED_INCENTIVE, "calculatedIncentive"),
                        incentiveApprovalEntityRoot.get(EntityConstants.STATUS, "status"),
                        incentiveApprovalEntityRoot.get(EntityConstants.REMARKS, "remarks"),
                        incentiveApprovalEntityRoot.get(EntityConstants.ACTION_BY, "actionBy"),
                        incentiveApprovalEntityRoot.get(EntityConstants.ACTION_DATE, "actionDate"),
                        incentiveApprovalEntityRoot.get(EntityConstants.ACTIVE, "active"),
                        incentiveApprovalEntityRoot.get(EntityConstants.CREATED_AT, "createdAt"),
                        incentiveApprovalEntityRoot.get(EntityConstants.MODIFIED_AT, "modifiedAt")
                )))
                .doOnNext(customQuery -> customQuery.where(cb.and(predicates.toArray(Predicate[]::new))))
                .doOnNext(customQuery -> customQuery.orderBy(
                        cb.desc(incentiveApprovalEntityRoot.get(EntityConstants.PERIOD)),
                        cb.desc(incentiveApprovalEntityRoot.get(EntityConstants.CREATED_AT))
                ))
                .doOnNext(customQuery -> {
                    if (isPagination) customQuery.limit(pageable.getPageSize()).offset(pageable.getOffset());
                }).map(CustomQuery::getQuery)
                .doOnNext(log::info)
                .map(databaseClient::sql)
                .flatMap(genericExecuteSpec -> genericExecuteSpec.mapProperties(IncentiveApprovalResponse.class).all())
                .collectList()
                .flatMap(tasks -> Mono.just(cb.customQueryBuilder()
                                .select(cb.count(incentiveApprovalEntityRoot.get(EntityConstants.UUID)))
                                .distinct(true))
                        .doOnNext(customQuery -> customQuery.where(cb.and(predicates.toArray(Predicate[]::new))))
                        .map(CustomQuery::getQuery)
                        .map(databaseClient::sql)
                        .flatMap(genericExecuteSpec -> genericExecuteSpec.map((row, metadata) -> row.get(0, Long.class)).one())
                        .defaultIfEmpty(0L)
                        .map(count -> new PageImpl<>(tasks, pageable, count)));
    }
}
