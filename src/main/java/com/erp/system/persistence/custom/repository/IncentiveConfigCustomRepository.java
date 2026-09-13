package com.erp.system.persistence.custom.repository;

import com.erp.system.common.util.ValidateUtil;
import com.erp.system.constants.EntityConstants;
import com.erp.system.payload.response.IncentiveConfigResponse;
import com.erp.system.persistence.custom.builder.*;
import com.erp.system.persistence.custom.constants.JoinType;
import com.erp.system.persistence.custom.constants.LikeOperator;
import com.erp.system.persistence.entity.DoctorEntity;
import com.erp.system.persistence.entity.IncentiveConfigEntity;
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
public class IncentiveConfigCustomRepository {

    private final DatabaseClient databaseClient;

    public IncentiveConfigCustomRepository(DatabaseClient databaseClient) {
        this.databaseClient = databaseClient;
    }

    public Mono<Page<IncentiveConfigResponse>> getIncentiveConfigList(String search, int page, int size) {
        CriteriaBuilder cb = new CriteriaBuilder();
        Root<IncentiveConfigEntity> incentiveConfigEntityRoot = cb.from(IncentiveConfigEntity.class);
        Root<DoctorEntity> doctorEntityRoot = cb.join(DoctorEntity.class, incentiveConfigEntityRoot.get(EntityConstants.DOCTOR_ID), EntityConstants.UUID, JoinType.LEFT_OUTER_JOIN);
        Root<UserEntity> userEntityRoot = cb.join(UserEntity.class, doctorEntityRoot.get(EntityConstants.USER_ID), EntityConstants.ID, JoinType.LEFT_OUTER_JOIN);

        List<Predicate> predicates = new ArrayList<>();
        predicates.add(cb.equals(incentiveConfigEntityRoot.get(EntityConstants.IS_DELETE), false));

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

        boolean isPagination = size > 0;
        Pageable pageable = isPagination ? PageRequest.of(page, size) : Pageable.unpaged();

        return Flux.just(cb.customQueryBuilder())
                .doOnNext(customQuery -> customQuery.select(cb.multiSelect(
                        incentiveConfigEntityRoot.get(EntityConstants.UUID, "uuid"),
                        incentiveConfigEntityRoot.get(EntityConstants.DOCTOR_ID, "doctorId"),
                        doctorNameColumn,
                        incentiveConfigEntityRoot.get(EntityConstants.TARGET_AMOUNT, "targetAmount"),
                        incentiveConfigEntityRoot.get(EntityConstants.INCENTIVE_PERCENTAGE, "incentivePercentage"),
                        incentiveConfigEntityRoot.get(EntityConstants.EFFECTIVE_DATE, "effectiveDate"),
                        incentiveConfigEntityRoot.get(EntityConstants.ACTIVE, "active"),
                        incentiveConfigEntityRoot.get(EntityConstants.CREATED_AT, "createdAt"),
                        incentiveConfigEntityRoot.get(EntityConstants.MODIFIED_AT, "modifiedAt")
                )))
                .doOnNext(customQuery -> customQuery.where(cb.and(predicates.toArray(Predicate[]::new))))
                .doOnNext(customQuery -> customQuery.orderBy(
                        cb.desc(incentiveConfigEntityRoot.get(EntityConstants.EFFECTIVE_DATE)),
                        cb.desc(incentiveConfigEntityRoot.get(EntityConstants.CREATED_AT))
                ))
                .doOnNext(customQuery -> {
                    if (isPagination) customQuery.limit(pageable.getPageSize()).offset(pageable.getOffset());
                }).map(CustomQuery::getQuery)
                .doOnNext(log::info)
                .map(databaseClient::sql)
                .flatMap(genericExecuteSpec -> genericExecuteSpec.mapProperties(IncentiveConfigResponse.class).all())
                .collectList()
                .flatMap(tasks -> Mono.just(cb.customQueryBuilder()
                                .select(cb.count(incentiveConfigEntityRoot.get(EntityConstants.UUID)))
                                .distinct(true))
                        .doOnNext(customQuery -> customQuery.where(cb.and(predicates.toArray(Predicate[]::new))))
                        .map(CustomQuery::getQuery)
                        .map(databaseClient::sql)
                        .flatMap(genericExecuteSpec -> genericExecuteSpec.map((row, metadata) -> row.get(0, Long.class)).one())
                        .defaultIfEmpty(0L)
                        .map(count -> new PageImpl<>(tasks, pageable, count)));
    }
}
