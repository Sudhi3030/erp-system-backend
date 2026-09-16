package com.erp.system.persistence.custom.repository;

import com.erp.system.common.util.ValidateUtil;
import com.erp.system.constants.EntityConstants;
import com.erp.system.payload.response.TaskResponse;
import com.erp.system.persistence.custom.builder.*;
import com.erp.system.persistence.custom.constants.LikeOperator;
import com.erp.system.persistence.entity.TaskEntity;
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
import java.util.UUID;

@Component
@Slf4j
@NoArgsConstructor(force = true)
public class TaskCustomRepository {

    private final DatabaseClient databaseClient;

    public TaskCustomRepository(DatabaseClient databaseClient) {
        this.databaseClient = databaseClient;
    }

    public Mono<Page<TaskResponse>> getTaskList(UUID userId, String search, int page, int size) {
        CriteriaBuilder cb = new CriteriaBuilder();
        Root<TaskEntity> taskEntityRoot = cb.from(TaskEntity.class);

        List<Predicate> predicates = new ArrayList<>();
        predicates.add(cb.equals(taskEntityRoot.get(EntityConstants.IS_DELETE), false));

        if (userId != null) {
            predicates.add(cb.equals(taskEntityRoot.get(EntityConstants.USER_ID), userId));
        }

        if (!ValidateUtil.isNullEmpty(search)) {
            String searchTerm = search.toLowerCase();

            predicates.add(
                    cb.or(
                            cb.like(cb.lower(taskEntityRoot.get(EntityConstants.TASK_DESCRIPTION)), searchTerm, LikeOperator.ALL),
                            cb.like(cb.lower(taskEntityRoot.get(EntityConstants.PRIORITY)), searchTerm, LikeOperator.ALL),
                            cb.like(cb.lower(taskEntityRoot.get(EntityConstants.STATUS)), searchTerm, LikeOperator.ALL)
                    )
            );
        }

        boolean isPagination = size > 0;
        Pageable pageable = isPagination ? PageRequest.of(page, size) : Pageable.unpaged();

        return Flux.just(cb.customQueryBuilder())
                .doOnNext(customQuery -> customQuery.select(cb.multiSelect(
                        taskEntityRoot.get(EntityConstants.UUID, "uuid"),
                        taskEntityRoot.get(EntityConstants.TASK_DESCRIPTION, "taskDescription"),
                        taskEntityRoot.get(EntityConstants.PRIORITY, "priority"),
                        taskEntityRoot.get(EntityConstants.STATUS, "status"),
                        taskEntityRoot.get(EntityConstants.TASK_DATE, "taskDate"),
                        taskEntityRoot.get(EntityConstants.USER_ID, "userId"),
                        taskEntityRoot.get(EntityConstants.ACTIVE, "active"),
                        taskEntityRoot.get(EntityConstants.CREATED_AT, "createdAt"),
                        taskEntityRoot.get(EntityConstants.MODIFIED_AT, "modifiedAt")
                )))
                .doOnNext(customQuery -> customQuery.where(cb.and(predicates.toArray(Predicate[]::new))))
                .doOnNext(customQuery -> customQuery.orderBy(
                        cb.desc(taskEntityRoot.get(EntityConstants.TASK_DATE)),
                        cb.desc(taskEntityRoot.get(EntityConstants.CREATED_AT))
                ))
                .doOnNext(customQuery -> {
                    if (isPagination) customQuery.limit(pageable.getPageSize()).offset(pageable.getOffset());
                }).map(CustomQuery::getQuery)
                .doOnNext(log::info)
                .map(databaseClient::sql)
                .flatMap(genericExecuteSpec -> genericExecuteSpec.mapProperties(TaskResponse.class).all())
                .collectList()
                .flatMap(tasks -> Mono.just(cb.customQueryBuilder()
                                .select(cb.count(taskEntityRoot.get(EntityConstants.UUID)))
                                .distinct(true))
                        .doOnNext(customQuery -> customQuery.where(cb.and(predicates.toArray(Predicate[]::new))))
                        .map(CustomQuery::getQuery)
                        .map(databaseClient::sql)
                        .flatMap(genericExecuteSpec -> genericExecuteSpec.map((row, metadata) -> row.get(0, Long.class)).one())
                        .defaultIfEmpty(0L)
                        .map(count -> new PageImpl<>(tasks, pageable, count)));
    }
}
