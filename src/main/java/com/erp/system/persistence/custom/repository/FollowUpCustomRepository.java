package com.erp.system.persistence.custom.repository;

import com.erp.system.common.util.ValidateUtil;
import com.erp.system.constants.EntityConstants;
import com.erp.system.payload.response.FollowUpResponse;
import com.erp.system.persistence.custom.builder.*;
import com.erp.system.persistence.custom.constants.LikeOperator;
import com.erp.system.persistence.entity.FollowUpEntity;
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
public class FollowUpCustomRepository {

    private final DatabaseClient databaseClient;

    public FollowUpCustomRepository(DatabaseClient databaseClient) {
        this.databaseClient = databaseClient;
    }

    public Mono<Page<FollowUpResponse>> getFollowUpList(String search, int page, int size) {
        CriteriaBuilder cb = new CriteriaBuilder();
        Root<FollowUpEntity> followUpEntityRoot = cb.from(FollowUpEntity.class);

        List<Predicate> predicates = new ArrayList<>();
        predicates.add(cb.equals(followUpEntityRoot.get(EntityConstants.IS_DELETE), false));

        if (!ValidateUtil.isNullEmpty(search)) {
            String searchTerm = search.toLowerCase();

            predicates.add(
                    cb.or(
                            cb.like(cb.lower(followUpEntityRoot.get(EntityConstants.PATIENT_NAME)), searchTerm, LikeOperator.ALL),
                            cb.like(cb.lower(followUpEntityRoot.get(EntityConstants.TYPE)), searchTerm, LikeOperator.ALL),
                            cb.like(cb.lower(followUpEntityRoot.get(EntityConstants.STATUS)), searchTerm, LikeOperator.ALL),
                            cb.like(cb.lower(followUpEntityRoot.get(EntityConstants.PRIORITY)), searchTerm, LikeOperator.ALL),
                            cb.like(cb.lower(followUpEntityRoot.get(EntityConstants.DESCRIPTION)), searchTerm, LikeOperator.ALL)
                    )
            );
        }

        boolean isPagination = size > 0;
        Pageable pageable = isPagination ? PageRequest.of(page, size) : Pageable.unpaged();

        return Flux.just(cb.customQueryBuilder())
                .doOnNext(customQuery -> customQuery.select(cb.multiSelect(
                        followUpEntityRoot.get(EntityConstants.UUID, "uuid"),
                        followUpEntityRoot.get(EntityConstants.DUE_DATE, "dueDate"),
                        followUpEntityRoot.get(EntityConstants.PATIENT_ID, "patientId"),
                        followUpEntityRoot.get(EntityConstants.PATIENT_NAME, "patientName"),
                        followUpEntityRoot.get(EntityConstants.DOCTOR_ID, "doctorId"),
                        followUpEntityRoot.get(EntityConstants.DOCTOR_NAME, "doctorName"),
                        followUpEntityRoot.get(EntityConstants.TYPE, "type"),
                        followUpEntityRoot.get(EntityConstants.PRIORITY, "priority"),
                        followUpEntityRoot.get(EntityConstants.STATUS, "status"),
                        followUpEntityRoot.get(EntityConstants.DESCRIPTION, "description"),
                        followUpEntityRoot.get(EntityConstants.CREATED_AT, "createdAt"),
                        followUpEntityRoot.get(EntityConstants.MODIFIED_AT, "modifiedAt")
                )))
                .doOnNext(customQuery -> customQuery.where(cb.and(predicates.toArray(Predicate[]::new))))
                .doOnNext(customQuery -> customQuery.orderBy(
                        cb.asc(followUpEntityRoot.get(EntityConstants.DUE_DATE))
                ))
                .doOnNext(customQuery -> {
                    if (isPagination) customQuery.limit(pageable.getPageSize()).offset(pageable.getOffset());
                }).map(CustomQuery::getQuery)
                .doOnNext(log::info)
                .map(databaseClient::sql)
                .flatMap(genericExecuteSpec -> genericExecuteSpec.mapProperties(FollowUpResponse.class).all())
                .collectList()
                .flatMap(tasks -> Mono.just(cb.customQueryBuilder()
                                .select(cb.count(followUpEntityRoot.get(EntityConstants.UUID)))
                                .distinct(true))
                        .doOnNext(customQuery -> customQuery.where(cb.and(predicates.toArray(Predicate[]::new))))
                        .map(CustomQuery::getQuery)
                        .map(databaseClient::sql)
                        .flatMap(genericExecuteSpec -> genericExecuteSpec.map((row, metadata) -> row.get(0, Long.class)).one())
                        .defaultIfEmpty(0L)
                        .map(count -> new PageImpl<>(tasks, pageable, count)));
    }
}
