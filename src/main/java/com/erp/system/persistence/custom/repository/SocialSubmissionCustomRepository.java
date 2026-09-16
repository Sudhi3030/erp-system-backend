package com.erp.system.persistence.custom.repository;

import com.erp.system.common.util.ValidateUtil;
import com.erp.system.constants.EntityConstants;
import com.erp.system.payload.response.SocialSubmissionResponse;
import com.erp.system.persistence.custom.builder.*;
import com.erp.system.persistence.custom.constants.JoinType;
import com.erp.system.persistence.custom.constants.LikeOperator;
import com.erp.system.persistence.entity.DoctorEntity;
import com.erp.system.persistence.entity.SocialSubmissionEntity;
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
import java.util.UUID;

@Component
@Slf4j
@NoArgsConstructor(force = true)
public class SocialSubmissionCustomRepository {

    private final DatabaseClient databaseClient;

    public SocialSubmissionCustomRepository(DatabaseClient databaseClient) {
        this.databaseClient = databaseClient;
    }

    public Mono<Page<SocialSubmissionResponse>> getSubmissionList(String search, String status, String contentType, int page, int size) {
        return getSubmissionList(null, search, status, contentType, page, size);
    }

    public Mono<Page<SocialSubmissionResponse>> getSubmissionList(UUID doctorId, String search, String status, String contentType, int page, int size) {
        CriteriaBuilder cb = new CriteriaBuilder();
        Root<SocialSubmissionEntity> socialSubmissionEntityRoot = cb.from(SocialSubmissionEntity.class);
        Root<DoctorEntity> doctorEntityRoot = cb.join(DoctorEntity.class, socialSubmissionEntityRoot.get(EntityConstants.DOCTOR_ID), EntityConstants.UUID, JoinType.LEFT_OUTER_JOIN);
        Root<UserEntity> userEntityRoot = cb.join(UserEntity.class, doctorEntityRoot.get(EntityConstants.USER_ID), EntityConstants.ID, JoinType.LEFT_OUTER_JOIN);

        List<Predicate> predicates = new ArrayList<>();
        predicates.add(cb.equals(socialSubmissionEntityRoot.get(EntityConstants.IS_DELETE), false));

        if (doctorId != null) {
            predicates.add(cb.equals(socialSubmissionEntityRoot.get(EntityConstants.DOCTOR_ID), doctorId));
        }

        Column doctorNameColumn = Column.builder()
                .columnName("COALESCE(" + doctorEntityRoot.get(EntityConstants.NAME).columnName() + ", " + userEntityRoot.get(EntityConstants.NAME).columnName() + ")")
                .alias("doctorName")
                .build();

        if (!ValidateUtil.isNullEmpty(search)) {
            String searchTerm = search.toLowerCase();
            Column doctorSearchName = Column.builder()
                    .columnName("COALESCE(" + doctorEntityRoot.get(EntityConstants.NAME).columnName() + ", " + userEntityRoot.get(EntityConstants.NAME).columnName() + ")")
                    .build();

            predicates.add(
                    cb.or(
                            cb.like(cb.lower(socialSubmissionEntityRoot.get(EntityConstants.TITLE)), searchTerm, LikeOperator.ALL),
                            cb.like(cb.lower(doctorSearchName), searchTerm, LikeOperator.ALL),
                            cb.like(cb.lower(socialSubmissionEntityRoot.get(EntityConstants.CONTENT_TYPE)), searchTerm, LikeOperator.ALL)
                    )
            );
        }

        if (!ValidateUtil.isNullEmpty(status)) {
            predicates.add(cb.equals(cb.lower(socialSubmissionEntityRoot.get(EntityConstants.STATUS)), status.trim().toLowerCase()));
        }

        if (!ValidateUtil.isNullEmpty(contentType)) {
            predicates.add(cb.equals(cb.lower(socialSubmissionEntityRoot.get(EntityConstants.CONTENT_TYPE)), contentType.trim().toLowerCase()));
        }

        boolean isPagination = size > 0;
        Pageable pageable = isPagination ? PageRequest.of(page, size) : Pageable.unpaged();

        return Flux.just(cb.customQueryBuilder())
                .doOnNext(customQuery -> customQuery.select(cb.multiSelect(
                        socialSubmissionEntityRoot.get(EntityConstants.UUID, "uuid"),
                        socialSubmissionEntityRoot.get(EntityConstants.DOCTOR_ID, "doctorId"),
                        doctorNameColumn,
                        socialSubmissionEntityRoot.get(EntityConstants.SUBMISSION_DATE, "submissionDate"),
                        socialSubmissionEntityRoot.get(EntityConstants.CONTENT_TYPE, "contentType"),
                        socialSubmissionEntityRoot.get(EntityConstants.TITLE, "title"),
                        socialSubmissionEntityRoot.get(EntityConstants.DESCRIPTION, "description"),
                        socialSubmissionEntityRoot.get(EntityConstants.CONTENT_CAPTION, "contentCaption"),
                        socialSubmissionEntityRoot.get(EntityConstants.URL_LINK, "urlLink"),
                        socialSubmissionEntityRoot.get(EntityConstants.LINK_DESCRIPTION, "linkDescription"),
                        socialSubmissionEntityRoot.get(EntityConstants.STATUS, "status"),
                        socialSubmissionEntityRoot.get(EntityConstants.REJECTION_REASON, "rejectionReason"),
                        socialSubmissionEntityRoot.get(EntityConstants.REVIEWED_BY, "reviewedBy"),
                        socialSubmissionEntityRoot.get(EntityConstants.REVIEWED_AT, "reviewedAt"),
                        socialSubmissionEntityRoot.get(EntityConstants.ACTIVE, "active"),
                        socialSubmissionEntityRoot.get(EntityConstants.CREATED_AT, "createdAt"),
                        socialSubmissionEntityRoot.get(EntityConstants.MODIFIED_AT, "modifiedAt")
                )))
                .doOnNext(customQuery -> customQuery.where(cb.and(predicates.toArray(Predicate[]::new))))
                .doOnNext(customQuery -> customQuery.orderBy(
                        cb.desc(socialSubmissionEntityRoot.get(EntityConstants.SUBMISSION_DATE)),
                        cb.desc(socialSubmissionEntityRoot.get(EntityConstants.CREATED_AT))
                ))
                .doOnNext(customQuery -> {
                    if (isPagination) customQuery.limit(pageable.getPageSize()).offset(pageable.getOffset());
                }).map(CustomQuery::getQuery)
                .doOnNext(log::info)
                .map(databaseClient::sql)
                .flatMap(genericExecuteSpec -> genericExecuteSpec.mapProperties(SocialSubmissionResponse.class).all())
                .collectList()
                .flatMap(tasks -> Mono.just(cb.customQueryBuilder()
                                .select(cb.count(socialSubmissionEntityRoot.get(EntityConstants.UUID)))
                                .distinct(true))
                        .doOnNext(customQuery -> customQuery.where(cb.and(predicates.toArray(Predicate[]::new))))
                        .map(CustomQuery::getQuery)
                        .map(databaseClient::sql)
                        .flatMap(genericExecuteSpec -> genericExecuteSpec.map((row, metadata) -> row.get(0, Long.class)).one())
                        .defaultIfEmpty(0L)
                        .map(count -> new PageImpl<>(tasks, pageable, count)));
    }
}
