package com.erp.system.persistence.custom.repository;

import com.erp.system.common.util.ValidateUtil;
import com.erp.system.constants.EntityConstants;
import com.erp.system.payload.response.DoctorResponse;
import com.erp.system.persistence.custom.builder.*;
import com.erp.system.persistence.custom.constants.JoinType;
import com.erp.system.persistence.custom.constants.LikeOperator;
import com.erp.system.persistence.entity.DoctorEntity;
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
public class DoctorCustomRepository {

    private final DatabaseClient databaseClient;

    public DoctorCustomRepository(DatabaseClient databaseClient) {
        this.databaseClient = databaseClient;
    }

    public Mono<Page<DoctorResponse>> getDoctorList(String search, int page, int size) {
        CriteriaBuilder cb = new CriteriaBuilder();
        Root<DoctorEntity> doctorEntityRoot = cb.from(DoctorEntity.class);
        Root<UserEntity> userEntityRoot = cb.join(UserEntity.class, doctorEntityRoot.get(EntityConstants.USER_ID), EntityConstants.ID, JoinType.LEFT_OUTER_JOIN);

        List<Predicate> predicates = new ArrayList<>();
        predicates.add(cb.equals(doctorEntityRoot.get(EntityConstants.IS_DELETE), false));

        Column nameColumn = Column.builder()
                .columnName("COALESCE(" + doctorEntityRoot.get(EntityConstants.NAME).columnName() + ", " + userEntityRoot.get(EntityConstants.NAME).columnName() + ")")
                .alias("name")
                .build();

        Column emailColumn = Column.builder()
                .columnName("COALESCE(" + doctorEntityRoot.get(EntityConstants.EMAIL).columnName() + ", " + userEntityRoot.get(EntityConstants.EMAIL).columnName() + ")")
                .alias("email")
                .build();

        Column phoneColumn = Column.builder()
                .columnName("COALESCE(" + doctorEntityRoot.get(EntityConstants.PHONE).columnName() + ", " + userEntityRoot.get(EntityConstants.PHONE).columnName() + ")")
                .alias("phone")
                .build();

        Column photoColumn = Column.builder()
                .columnName("COALESCE(" + doctorEntityRoot.get(EntityConstants.PHOTO).columnName() + ", " + userEntityRoot.get(EntityConstants.PHOTO).columnName() + ")")
                .alias("photo")
                .build();

        Column activeColumn = Column.builder()
                .columnName("COALESCE(" + doctorEntityRoot.get(EntityConstants.ACTIVE).columnName() + ", " + userEntityRoot.get(EntityConstants.ACTIVE).columnName() + ", true)")
                .alias("active")
                .build();

        Column userIdColumn = Column.builder()
                .columnName("COALESCE(" + doctorEntityRoot.get(EntityConstants.USER_ID).columnName() + ", " + userEntityRoot.get(EntityConstants.ID).columnName() + ")")
                .alias("userId")
                .build();

        if (!ValidateUtil.isNullEmpty(search)) {
            String searchTerm = search.toLowerCase();

            predicates.add(
                    cb.or(
                            cb.like(cb.lower(Column.builder().columnName("COALESCE(" + doctorEntityRoot.get(EntityConstants.NAME).columnName() + ", " + userEntityRoot.get(EntityConstants.NAME).columnName() + ")").build()), searchTerm, LikeOperator.ALL),
                            cb.like(cb.lower(Column.builder().columnName("COALESCE(" + doctorEntityRoot.get(EntityConstants.EMAIL).columnName() + ", " + userEntityRoot.get(EntityConstants.EMAIL).columnName() + ")").build()), searchTerm, LikeOperator.ALL),
                            cb.like(cb.lower(doctorEntityRoot.get(EntityConstants.SPECIALITY)), searchTerm, LikeOperator.ALL)
                    )
            );
        }

        boolean isPagination = size > 0;
        Pageable pageable = isPagination ? PageRequest.of(page, size) : Pageable.unpaged();

        return Flux.just(cb.customQueryBuilder())
                .doOnNext(customQuery -> customQuery.select(cb.multiSelect(
                        doctorEntityRoot.get(EntityConstants.UUID, "uuid"),
                        userIdColumn,
                        nameColumn,
                        emailColumn,
                        phoneColumn,
                        photoColumn,
                        activeColumn,
                        doctorEntityRoot.get(EntityConstants.SPECIALITY, "speciality"),
                        doctorEntityRoot.get(EntityConstants.DEGREE, "degree"),
                        doctorEntityRoot.get(EntityConstants.EXPERIENCE, "experience"),
                        doctorEntityRoot.get(EntityConstants.FEES, "fees"),
                        doctorEntityRoot.get(EntityConstants.SALARY, "salary"),
                        doctorEntityRoot.get(EntityConstants.ADDRESS1, "address1"),
                        doctorEntityRoot.get(EntityConstants.ADDRESS2, "address2"),
                        doctorEntityRoot.get(EntityConstants.ABOUT, "about"),
                        doctorEntityRoot.get(EntityConstants.AVAILABLE, "available"),
                        doctorEntityRoot.get(EntityConstants.CREATED_AT, "createdAt"),
                        doctorEntityRoot.get(EntityConstants.MODIFIED_AT, "modifiedAt")
                )))
                .doOnNext(customQuery -> customQuery.where(cb.and(predicates.toArray(Predicate[]::new))))
                .doOnNext(customQuery -> customQuery.orderBy(
                        cb.desc(doctorEntityRoot.get(EntityConstants.CREATED_AT))
                ))
                .doOnNext(customQuery -> {
                    if (isPagination) customQuery.limit(pageable.getPageSize()).offset(pageable.getOffset());
                }).map(CustomQuery::getQuery)
                .doOnNext(log::info)
                .map(databaseClient::sql)
                .flatMap(genericExecuteSpec -> genericExecuteSpec.mapProperties(DoctorResponse.class).all())
                .collectList()
                .flatMap(tasks -> Mono.just(cb.customQueryBuilder()
                                .select(cb.count(doctorEntityRoot.get(EntityConstants.UUID)))
                                .distinct(true))
                        .doOnNext(customQuery -> customQuery.where(cb.and(predicates.toArray(Predicate[]::new))))
                        .map(CustomQuery::getQuery)
                        .map(databaseClient::sql)
                        .flatMap(genericExecuteSpec -> genericExecuteSpec.map((row, metadata) -> row.get(0, Long.class)).one())
                        .defaultIfEmpty(0L)
                        .map(count -> new PageImpl<>(tasks, pageable, count)));
    }
}
