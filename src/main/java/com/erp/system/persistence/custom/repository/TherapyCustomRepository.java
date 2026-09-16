package com.erp.system.persistence.custom.repository;

import com.erp.system.common.util.ValidateUtil;
import com.erp.system.constants.EntityConstants;
import com.erp.system.payload.response.TherapyResponse;
import com.erp.system.persistence.custom.builder.*;
import com.erp.system.persistence.custom.constants.LikeOperator;
import com.erp.system.persistence.entity.TherapyEntity;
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
public class TherapyCustomRepository {

    private final DatabaseClient databaseClient;

    public TherapyCustomRepository(DatabaseClient databaseClient) {
        this.databaseClient = databaseClient;
    }

    public Mono<Page<TherapyResponse>> getTherapyList(String search, int page, int size) {
        CriteriaBuilder cb = new CriteriaBuilder();
        Root<TherapyEntity> therapyEntityRoot = cb.from(TherapyEntity.class);

        List<Predicate> predicates = new ArrayList<>();
        predicates.add(cb.equals(therapyEntityRoot.get(EntityConstants.IS_DELETE), false));

        if (!ValidateUtil.isNullEmpty(search)) {
            String searchTerm = search.toLowerCase();

            predicates.add(
                    cb.or(
                            cb.like(cb.lower(therapyEntityRoot.get(EntityConstants.NAME)), searchTerm, LikeOperator.ALL)
                    )
            );
        }

        boolean isPagination = size > 0;
        Pageable pageable = isPagination ? PageRequest.of(page, size) : Pageable.unpaged();

        return Flux.just(cb.customQueryBuilder())
                .doOnNext(customQuery -> customQuery.select(cb.multiSelect(
                        therapyEntityRoot.get(EntityConstants.UUID, "uuid"),
                        therapyEntityRoot.get(EntityConstants.NAME, "name"),
                        therapyEntityRoot.get(EntityConstants.DURATION, "duration"),
                        therapyEntityRoot.get(EntityConstants.PRICE, "price"),
                        therapyEntityRoot.get(EntityConstants.ACTIVE, "active"),
                        therapyEntityRoot.get(EntityConstants.CREATED_AT, "createdAt"),
                        therapyEntityRoot.get(EntityConstants.MODIFIED_AT, "modifiedAt")
                )))
                .doOnNext(customQuery -> customQuery.where(cb.and(predicates.toArray(Predicate[]::new))))
                .doOnNext(customQuery -> customQuery.orderBy(
                        cb.desc(therapyEntityRoot.get(EntityConstants.CREATED_AT))
                ))
                .doOnNext(customQuery -> {
                    if (isPagination) customQuery.limit(pageable.getPageSize()).offset(pageable.getOffset());
                }).map(CustomQuery::getQuery)
                .doOnNext(log::info)
                .map(databaseClient::sql)
                .flatMap(genericExecuteSpec -> genericExecuteSpec.mapProperties(TherapyResponse.class).all())
                .collectList()
                .flatMap(therapies -> Mono.just(cb.customQueryBuilder()
                                .select(cb.count(therapyEntityRoot.get(EntityConstants.UUID)))
                                .distinct(true))
                        .doOnNext(customQuery -> customQuery.where(cb.and(predicates.toArray(Predicate[]::new))))
                        .map(CustomQuery::getQuery)
                        .map(databaseClient::sql)
                        .flatMap(genericExecuteSpec -> genericExecuteSpec.map((row, metadata) -> row.get(0, Long.class)).one())
                        .defaultIfEmpty(0L)
                        .map(count -> new PageImpl<>(therapies, pageable, count)));
    }
}
