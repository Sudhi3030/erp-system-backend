package com.erp.system.persistence.custom.repository;

import com.erp.system.constants.EntityConstants;
import com.erp.system.payload.response.DoctorRevenueResponse;
import com.erp.system.payload.response.RevenueComparisonResponse;
import com.erp.system.persistence.custom.builder.*;
import com.erp.system.persistence.custom.constants.JoinType;
import com.erp.system.persistence.entity.AppointmentEntity;
import com.erp.system.persistence.entity.DoctorEntity;
import com.erp.system.persistence.entity.UserEntity;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Component
@Slf4j
@NoArgsConstructor(force = true)
public class RevenueCustomRepository {

    private final DatabaseClient databaseClient;

    public RevenueCustomRepository(DatabaseClient databaseClient) {
        this.databaseClient = databaseClient;
    }

    public Flux<DoctorRevenueResponse> getDoctorRevenueReport(UUID doctorId, String period) {
        CriteriaBuilder cb = new CriteriaBuilder();
        Root<AppointmentEntity> appointmentRoot = cb.from(AppointmentEntity.class);
        Root<DoctorEntity> doctorRoot = cb.join(DoctorEntity.class, appointmentRoot.get(EntityConstants.DOCTOR_ID), EntityConstants.UUID, JoinType.JOIN);
        Root<UserEntity> userRoot = cb.join(UserEntity.class, doctorRoot.get(EntityConstants.USER_ID), EntityConstants.ID, JoinType.LEFT_OUTER_JOIN);

        List<Predicate> predicates = new ArrayList<>();
        predicates.add(cb.equals(appointmentRoot.get(EntityConstants.IS_DELETE), false));
        predicates.add(cb.equals(doctorRoot.get(EntityConstants.IS_DELETE), false));
        predicates.add(cb.equals(cb.lower(appointmentRoot.get(EntityConstants.STATUS)), "completed"));

        if (doctorId != null) {
            predicates.add(cb.equals(appointmentRoot.get(EntityConstants.DOCTOR_ID), doctorId));
        }

        applyPeriodFilter(cb, appointmentRoot, predicates, period);

        Column doctorNameColumn = Column.builder()
                .columnName("COALESCE(" + doctorRoot.get(EntityConstants.NAME).columnName() + ", " + userRoot.get(EntityConstants.NAME).columnName() + ")")
                .alias("doctorName")
                .build();

        Column completedCountColumn = Column.builder()
                .columnName("COUNT(" + appointmentRoot.get(EntityConstants.UUID).columnName() + ")")
                .alias("completedAppointments")
                .build();

        Column totalRevenueColumn = Column.builder()
                .columnName("COALESCE(SUM(" + doctorRoot.get(EntityConstants.FEES).columnName() + "), 0.00)")
                .alias("totalRevenue")
                .build();

        String query = cb.customQueryBuilder()
                .select(cb.multiSelect(
                        doctorRoot.get(EntityConstants.UUID, "doctorId"),
                        doctorNameColumn,
                        completedCountColumn,
                        totalRevenueColumn
                ))
                .where(cb.and(predicates.toArray(Predicate[]::new)))
                .getQuery() + " GROUP BY " + doctorRoot.get(EntityConstants.UUID).columnName() + ", " + doctorNameColumn.columnName();

        log.info("Doctor revenue query: {}", query);

        return databaseClient.sql(query)
                .mapProperties(DoctorRevenueResponse.class)
                .all()
                .map(resp -> {
                    resp.setPeriod(period);
                    return resp;
                });
    }

    public Flux<RevenueComparisonResponse> getRevenueComparison(String period) {
        CriteriaBuilder cb = new CriteriaBuilder();
        Root<DoctorEntity> doctorRoot = cb.from(DoctorEntity.class);
        Root<UserEntity> userRoot = cb.join(UserEntity.class, doctorRoot.get(EntityConstants.USER_ID), EntityConstants.ID, JoinType.LEFT_OUTER_JOIN);
        Root<AppointmentEntity> appointmentRoot = cb.join(AppointmentEntity.class, doctorRoot.get(EntityConstants.UUID), EntityConstants.DOCTOR_ID, JoinType.LEFT_OUTER_JOIN);

        LocalDate[] dateRange = getDateRangeForPeriod(period);
        String appointmentDateCol = appointmentRoot.get(EntityConstants.APPOINTMENT_DATE).columnName();
        String appointmentStatusCol = appointmentRoot.get(EntityConstants.STATUS).columnName();
        String appointmentDeleteCol = appointmentRoot.get(EntityConstants.IS_DELETE).columnName();
        String feesCol = doctorRoot.get(EntityConstants.FEES).columnName();
        String doctorUuidCol = doctorRoot.get(EntityConstants.UUID).columnName();
        String doctorNameCol = "COALESCE(" + doctorRoot.get(EntityConstants.NAME).columnName() + ", " + userRoot.get(EntityConstants.NAME).columnName() + ")";

        String dateCondition = "";
        if (dateRange[0] != null && dateRange[1] != null) {
            dateCondition = String.format(" AND %s BETWEEN '%s' AND '%s'", appointmentDateCol, dateRange[0], dateRange[1]);
        } else if (dateRange[0] != null) {
            dateCondition = String.format(" AND %s = '%s'", appointmentDateCol, dateRange[0]);
        }

        String sql = String.format(
                "SELECT %s AS doctorId, %s AS doctorName, " +
                "COUNT(CASE WHEN LOWER(%s) = 'completed' AND %s = false%s THEN 1 END) AS completedAppointments, " +
                "COALESCE(SUM(CASE WHEN LOWER(%s) = 'completed' AND %s = false%s THEN %s ELSE 0 END), 0.00) AS generatedRevenue " +
                "FROM doctor %s " +
                "LEFT JOIN users %s ON %s.%s = %s.%s " +
                "LEFT JOIN appointment %s ON %s.%s = %s.%s " +
                "WHERE %s.%s = false " +
                "GROUP BY %s, %s " +
                "ORDER BY generatedRevenue DESC",
                doctorUuidCol, doctorNameCol,
                appointmentStatusCol, appointmentDeleteCol, dateCondition,
                appointmentStatusCol, appointmentDeleteCol, dateCondition, feesCol,
                doctorRoot.getAlias(),
                userRoot.getAlias(), doctorRoot.getAlias(), EntityConstants.USER_ID, userRoot.getAlias(), EntityConstants.ID,
                appointmentRoot.getAlias(), doctorRoot.getAlias(), EntityConstants.UUID, appointmentRoot.getAlias(), EntityConstants.DOCTOR_ID,
                doctorRoot.getAlias(), EntityConstants.IS_DELETE,
                doctorUuidCol, doctorNameCol
        );

        log.info("Revenue comparison query: {}", sql);

        return databaseClient.sql(sql)
                .mapProperties(RevenueComparisonResponse.class)
                .all()
                .index()
                .map(tuple -> {
                    RevenueComparisonResponse resp = tuple.getT2();
                    resp.setRank((int) (tuple.getT1() + 1));
                    return resp;
                });
    }

    public Mono<BigDecimal> getTotalCompletedRevenue(LocalDate fromDate, LocalDate toDate) {
        CriteriaBuilder cb = new CriteriaBuilder();
        Root<AppointmentEntity> appointmentRoot = cb.from(AppointmentEntity.class);
        Root<DoctorEntity> doctorRoot = cb.join(DoctorEntity.class, appointmentRoot.get(EntityConstants.DOCTOR_ID), EntityConstants.UUID, JoinType.JOIN);

        List<Predicate> predicates = new ArrayList<>();
        predicates.add(cb.equals(appointmentRoot.get(EntityConstants.IS_DELETE), false));
        predicates.add(cb.equals(doctorRoot.get(EntityConstants.IS_DELETE), false));
        predicates.add(cb.equals(cb.lower(appointmentRoot.get(EntityConstants.STATUS)), "completed"));

        if (fromDate != null) {
            predicates.add(cb.greaterThanEqual(appointmentRoot.get(EntityConstants.APPOINTMENT_DATE), fromDate));
        }

        if (toDate != null) {
            predicates.add(cb.lessThanEqual(appointmentRoot.get(EntityConstants.APPOINTMENT_DATE), toDate));
        }

        Column totalRevenueColumn = Column.builder()
                .columnName("COALESCE(SUM(" + doctorRoot.get(EntityConstants.FEES).columnName() + "), 0.00)")
                .alias("totalRevenue")
                .build();

        String query = cb.customQueryBuilder()
                .select(cb.multiSelect(totalRevenueColumn))
                .where(cb.and(predicates.toArray(Predicate[]::new)))
                .getQuery();

        return databaseClient.sql(query)
                .map((row, metadata) -> row.get(0, BigDecimal.class))
                .one()
                .defaultIfEmpty(BigDecimal.ZERO);
    }

    private void applyPeriodFilter(CriteriaBuilder cb, Root<AppointmentEntity> appointmentRoot, List<Predicate> predicates, String period) {
        LocalDate[] range = getDateRangeForPeriod(period);
        if (range[0] != null && range[1] != null) {
            predicates.add(cb.between(appointmentRoot.get(EntityConstants.APPOINTMENT_DATE), range[0], range[1]));
        } else if (range[0] != null) {
            predicates.add(cb.equals(appointmentRoot.get(EntityConstants.APPOINTMENT_DATE), range[0]));
        }
    }

    private LocalDate[] getDateRangeForPeriod(String period) {
        if (period == null) {
            return new LocalDate[]{null, null};
        }
        String p = period.trim().toLowerCase();
        LocalDate today = LocalDate.now();

        if (p.contains("day") || p.contains("today")) {
            return new LocalDate[]{today, today};
        } else if (p.contains("week")) {
            LocalDate start = today.with(DayOfWeek.MONDAY);
            LocalDate end = today.with(DayOfWeek.SUNDAY);
            return new LocalDate[]{start, end};
        } else if (p.contains("month")) {
            LocalDate start = today.withDayOfMonth(1);
            LocalDate end = today.withDayOfMonth(today.lengthOfMonth());
            return new LocalDate[]{start, end};
        } else if (p.contains("year")) {
            LocalDate start = today.withDayOfYear(1);
            LocalDate end = today.withDayOfYear(today.lengthOfYear());
            return new LocalDate[]{start, end};
        }
        return new LocalDate[]{null, null};
    }
}
