package com.erp.system.persistence.custom.repository;

import com.erp.system.common.util.ValidateUtil;
import com.erp.system.constants.EntityConstants;
import com.erp.system.payload.response.PayrollResponse;
import com.erp.system.persistence.custom.builder.*;
import com.erp.system.persistence.custom.constants.JoinType;
import com.erp.system.persistence.custom.constants.LikeOperator;
import com.erp.system.persistence.entity.DoctorEntity;
import com.erp.system.persistence.entity.PayrollEntity;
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
public class PayrollCustomRepository {

    private final DatabaseClient databaseClient;

    public PayrollCustomRepository(DatabaseClient databaseClient) {
        this.databaseClient = databaseClient;
    }

    public Mono<Page<PayrollResponse>> getPayrollList(String search, String period, String status, int page, int size) {
        CriteriaBuilder cb = new CriteriaBuilder();
        Root<PayrollEntity> payrollEntityRoot = cb.from(PayrollEntity.class);
        Root<DoctorEntity> doctorEntityRoot = cb.join(DoctorEntity.class, payrollEntityRoot.get(EntityConstants.DOCTOR_ID), EntityConstants.UUID, JoinType.LEFT_OUTER_JOIN);
        Root<UserEntity> userEntityRoot = cb.join(UserEntity.class, doctorEntityRoot.get(EntityConstants.USER_ID), EntityConstants.ID, JoinType.LEFT_OUTER_JOIN);

        List<Predicate> predicates = new ArrayList<>();
        predicates.add(cb.equals(payrollEntityRoot.get(EntityConstants.IS_DELETE), false));

        Column doctorNameColumn = Column.builder()
                .columnName("COALESCE(" + doctorEntityRoot.get(EntityConstants.NAME).columnName() + ", " + userEntityRoot.get(EntityConstants.NAME).columnName() + ")")
                .alias("doctorName")
                .build();

        if (!ValidateUtil.isNullEmpty(search)) {
            String searchTerm = search.toLowerCase();

            predicates.add(
                    cb.or(
                            cb.like(cb.lower(doctorNameColumn), searchTerm, LikeOperator.ALL),
                            cb.like(cb.lower(payrollEntityRoot.get(EntityConstants.PERIOD)), searchTerm, LikeOperator.ALL),
                            cb.like(cb.lower(payrollEntityRoot.get(EntityConstants.STATUS)), searchTerm, LikeOperator.ALL)
                    )
            );
        }

        if (!ValidateUtil.isNullEmpty(period)) {
            predicates.add(cb.equals(payrollEntityRoot.get(EntityConstants.PERIOD), period.trim()));
        }

        if (!ValidateUtil.isNullEmpty(status) && !"All Statuses".equalsIgnoreCase(status.trim())) {
            predicates.add(cb.equals(cb.lower(payrollEntityRoot.get(EntityConstants.STATUS)), status.trim().toLowerCase()));
        }

        boolean isPagination = size > 0;
        Pageable pageable = isPagination ? PageRequest.of(page, size) : Pageable.unpaged();

        return Flux.just(cb.customQueryBuilder())
                .doOnNext(customQuery -> customQuery.select(cb.multiSelect(
                        payrollEntityRoot.get(EntityConstants.UUID, "uuid"),
                        payrollEntityRoot.get(EntityConstants.DOCTOR_ID, "doctorId"),
                        doctorNameColumn,
                        payrollEntityRoot.get(EntityConstants.PERIOD, "period"),
                        payrollEntityRoot.get(EntityConstants.BASE_SALARY, "baseSalary"),
                        payrollEntityRoot.get(EntityConstants.TOTAL_INCENTIVE, "totalIncentive"),
                        payrollEntityRoot.get(EntityConstants.GROSS_EARNINGS, "grossEarnings"),
                        payrollEntityRoot.get(EntityConstants.CONSULTATION_REVENUE, "consultationRevenue"),
                        payrollEntityRoot.get(EntityConstants.CONSULTATION_INCENTIVE, "consultationIncentive"),
                        payrollEntityRoot.get(EntityConstants.TREATMENT_REVENUE, "treatmentRevenue"),
                        payrollEntityRoot.get(EntityConstants.TREATMENT_INCENTIVE, "treatmentIncentive"),
                        payrollEntityRoot.get(EntityConstants.PACKAGE_REVENUE, "packageRevenue"),
                        payrollEntityRoot.get(EntityConstants.PACKAGE_INCENTIVE, "packageIncentive"),
                        payrollEntityRoot.get(EntityConstants.TOTAL_REVENUE_INCENTIVE, "totalRevenueIncentive"),
                        payrollEntityRoot.get(EntityConstants.FOLLOW_UP_COUNT, "followUpCount"),
                        payrollEntityRoot.get(EntityConstants.FOLLOW_UP_INCENTIVE, "followUpIncentive"),
                        payrollEntityRoot.get(EntityConstants.SOCIAL_COUNT, "socialCount"),
                        payrollEntityRoot.get(EntityConstants.SOCIAL_INCENTIVE, "socialIncentive"),
                        payrollEntityRoot.get(EntityConstants.TOTAL_ACTIVITY_INCENTIVE, "totalActivityIncentive"),
                        payrollEntityRoot.get(EntityConstants.STATUS, "status"),
                        payrollEntityRoot.get(EntityConstants.GENERATED_AT, "generatedAt"),
                        payrollEntityRoot.get(EntityConstants.GENERATED_BY, "generatedBy"),
                        payrollEntityRoot.get(EntityConstants.ACTIVE, "active"),
                        payrollEntityRoot.get(EntityConstants.CREATED_AT, "createdAt"),
                        payrollEntityRoot.get(EntityConstants.MODIFIED_AT, "modifiedAt")
                )))
                .doOnNext(customQuery -> customQuery.where(cb.and(predicates.toArray(Predicate[]::new))))
                .doOnNext(customQuery -> customQuery.orderBy(
                        cb.desc(payrollEntityRoot.get(EntityConstants.PERIOD)),
                        cb.desc(payrollEntityRoot.get(EntityConstants.CREATED_AT))
                ))
                .doOnNext(customQuery -> {
                    if (isPagination) customQuery.limit(pageable.getPageSize()).offset(pageable.getOffset());
                }).map(CustomQuery::getQuery)
                .doOnNext(log::info)
                .map(databaseClient::sql)
                .flatMap(genericExecuteSpec -> genericExecuteSpec.mapProperties(PayrollResponse.class).all())
                .collectList()
                .flatMap(payrolls -> Mono.just(cb.customQueryBuilder()
                                .select(cb.count(payrollEntityRoot.get(EntityConstants.UUID)))
                                .distinct(true))
                        .doOnNext(customQuery -> customQuery.where(cb.and(predicates.toArray(Predicate[]::new))))
                        .map(CustomQuery::getQuery)
                        .map(databaseClient::sql)
                        .flatMap(genericExecuteSpec -> genericExecuteSpec.map((row, metadata) -> row.get(0, Long.class)).one())
                        .defaultIfEmpty(0L)
                        .map(count -> new PageImpl<>(payrolls, pageable, count)));
    }

    public Mono<PayrollResponse> getPayrollJoinedById(UUID id) {
        CriteriaBuilder cb = new CriteriaBuilder();
        Root<PayrollEntity> payrollEntityRoot = cb.from(PayrollEntity.class);
        Root<DoctorEntity> doctorEntityRoot = cb.join(DoctorEntity.class, payrollEntityRoot.get(EntityConstants.DOCTOR_ID), EntityConstants.UUID, JoinType.LEFT_OUTER_JOIN);
        Root<UserEntity> userEntityRoot = cb.join(UserEntity.class, doctorEntityRoot.get(EntityConstants.USER_ID), EntityConstants.ID, JoinType.LEFT_OUTER_JOIN);

        Column doctorNameColumn = Column.builder()
                .columnName("COALESCE(" + doctorEntityRoot.get(EntityConstants.NAME).columnName() + ", " + userEntityRoot.get(EntityConstants.NAME).columnName() + ")")
                .alias("doctorName")
                .build();

        List<Predicate> predicates = new ArrayList<>();
        predicates.add(cb.equals(payrollEntityRoot.get(EntityConstants.UUID), id));
        predicates.add(cb.equals(payrollEntityRoot.get(EntityConstants.IS_DELETE), false));

        String query = cb.customQueryBuilder()
                .select(cb.multiSelect(
                        payrollEntityRoot.get(EntityConstants.UUID, "uuid"),
                        payrollEntityRoot.get(EntityConstants.DOCTOR_ID, "doctorId"),
                        doctorNameColumn,
                        payrollEntityRoot.get(EntityConstants.PERIOD, "period"),
                        payrollEntityRoot.get(EntityConstants.BASE_SALARY, "baseSalary"),
                        payrollEntityRoot.get(EntityConstants.TOTAL_INCENTIVE, "totalIncentive"),
                        payrollEntityRoot.get(EntityConstants.GROSS_EARNINGS, "grossEarnings"),
                        payrollEntityRoot.get(EntityConstants.CONSULTATION_REVENUE, "consultationRevenue"),
                        payrollEntityRoot.get(EntityConstants.CONSULTATION_INCENTIVE, "consultationIncentive"),
                        payrollEntityRoot.get(EntityConstants.TREATMENT_REVENUE, "treatmentRevenue"),
                        payrollEntityRoot.get(EntityConstants.TREATMENT_INCENTIVE, "treatmentIncentive"),
                        payrollEntityRoot.get(EntityConstants.PACKAGE_REVENUE, "packageRevenue"),
                        payrollEntityRoot.get(EntityConstants.PACKAGE_INCENTIVE, "packageIncentive"),
                        payrollEntityRoot.get(EntityConstants.TOTAL_REVENUE_INCENTIVE, "totalRevenueIncentive"),
                        payrollEntityRoot.get(EntityConstants.FOLLOW_UP_COUNT, "followUpCount"),
                        payrollEntityRoot.get(EntityConstants.FOLLOW_UP_INCENTIVE, "followUpIncentive"),
                        payrollEntityRoot.get(EntityConstants.SOCIAL_COUNT, "socialCount"),
                        payrollEntityRoot.get(EntityConstants.SOCIAL_INCENTIVE, "socialIncentive"),
                        payrollEntityRoot.get(EntityConstants.TOTAL_ACTIVITY_INCENTIVE, "totalActivityIncentive"),
                        payrollEntityRoot.get(EntityConstants.STATUS, "status"),
                        payrollEntityRoot.get(EntityConstants.GENERATED_AT, "generatedAt"),
                        payrollEntityRoot.get(EntityConstants.GENERATED_BY, "generatedBy"),
                        payrollEntityRoot.get(EntityConstants.ACTIVE, "active"),
                        payrollEntityRoot.get(EntityConstants.CREATED_AT, "createdAt"),
                        payrollEntityRoot.get(EntityConstants.MODIFIED_AT, "modifiedAt")
                ))
                .where(cb.and(predicates.toArray(Predicate[]::new)))
                .getQuery();

        return databaseClient.sql(query)
                .mapProperties(PayrollResponse.class)
                .one();
    }
}
