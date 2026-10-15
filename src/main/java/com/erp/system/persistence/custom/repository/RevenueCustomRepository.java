package com.erp.system.persistence.custom.repository;

import com.erp.system.constants.EntityConstants;
import com.erp.system.payload.response.DoctorRevenueResponse;
import com.erp.system.payload.response.RevenueComparisonResponse;
import com.erp.system.persistence.custom.builder.*;
import com.erp.system.persistence.custom.constants.JoinType;
import com.erp.system.persistence.entity.AppointmentEntity;
import com.erp.system.persistence.entity.DoctorEntity;
import com.erp.system.persistence.entity.UserEntity;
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
public class RevenueCustomRepository {

    private final DatabaseClient databaseClient;

    public RevenueCustomRepository(DatabaseClient databaseClient) {
        this.databaseClient = databaseClient;
    }

    public Flux<DoctorRevenueResponse> getDoctorRevenueReport(UUID doctorId, String period) {
        LocalDate[] range = getDateRangeForPeriod(period);
        String appDateFilter = "";
        String invDateFilter = "";
        if (range[0] != null && range[1] != null) {
            appDateFilter = String.format(" AND a.appointment_date BETWEEN '%s' AND '%s'", range[0], range[1]);
            invDateFilter = String.format(" AND i.issue_date BETWEEN '%s' AND '%s'", range[0], range[1]);
        } else if (range[0] != null) {
            appDateFilter = String.format(" AND a.appointment_date = '%s'", range[0]);
            invDateFilter = String.format(" AND i.issue_date = '%s'", range[0]);
        }

        String doctorFilter = "";
        if (doctorId != null) {
            doctorFilter = String.format(" AND (d.uuid = '%s' OR d.user_id = '%s')", doctorId, doctorId);
        }

        String sql = String.format(
                "SELECT " +
                "    d.uuid AS doctorId, " +
                "    COALESCE(d.name, u.name, 'Doctor') AS doctorName, " +
                "    COALESCE(app_stats.completedAppointments, 0) AS completedAppointments, " +
                "    (COALESCE(app_stats.appRevenue, 0.00) + COALESCE(inv_stats.invRevenue, 0.00)) AS totalRevenue " +
                "FROM doctor d " +
                "LEFT JOIN users u ON d.user_id = u.id " +
                "LEFT JOIN (" +
                "    SELECT " +
                "        a.doctor_id, " +
                "        COUNT(a.uuid) AS completedAppointments, " +
                "        COALESCE(SUM(doc.fees), 0.00) AS appRevenue " +
                "    FROM appointment a " +
                "    JOIN doctor doc ON a.doctor_id = doc.uuid " +
                "    WHERE a.is_delete = false AND LOWER(a.status) = 'completed'%s " +
                "    GROUP BY a.doctor_id " +
                ") app_stats ON d.uuid = app_stats.doctor_id " +
                "LEFT JOIN (" +
                "    SELECT " +
                "        p.assigned_doctor, " +
                "        COALESCE(SUM(i.amount_paid), 0.00) AS invRevenue " +
                "    FROM invoices i " +
                "    JOIN patient p ON i.patient_id = p.uuid " +
                "    WHERE i.is_delete = false AND (LOWER(i.status) = 'paid' OR i.amount_paid > 0)%s " +
                "    GROUP BY p.assigned_doctor " +
                ") inv_stats ON d.uuid = inv_stats.assigned_doctor " +
                "WHERE d.is_delete = false%s " +
                "ORDER BY totalRevenue DESC",
                appDateFilter, invDateFilter, doctorFilter
        );

        log.info("Doctor revenue query: {}", sql);

        return databaseClient.sql(sql)
                .mapProperties(DoctorRevenueResponse.class)
                .all()
                .map(resp -> {
                    resp.setPeriod(period);
                    resp.setRevenue(resp.getTotalRevenue());
                    resp.setAttributionNote("TBD: Revenue currently attributed entirely to the assigning doctor of the invoice.");
                    return resp;
                });
    }

    public Flux<RevenueComparisonResponse> getRevenueComparison(String period) {
        LocalDate[] range = getDateRangeForPeriod(period);
        String appDateFilter = "";
        String invDateFilter = "";
        if (range[0] != null && range[1] != null) {
            appDateFilter = String.format(" AND a.appointment_date BETWEEN '%s' AND '%s'", range[0], range[1]);
            invDateFilter = String.format(" AND i.issue_date BETWEEN '%s' AND '%s'", range[0], range[1]);
        } else if (range[0] != null) {
            appDateFilter = String.format(" AND a.appointment_date = '%s'", range[0]);
            invDateFilter = String.format(" AND i.issue_date = '%s'", range[0]);
        }

        String sql = String.format(
                "SELECT " +
                "    d.uuid AS doctorId, " +
                "    COALESCE(d.name, u.name, 'Doctor') AS doctorName, " +
                "    COALESCE(app_stats.completedAppointments, 0) AS completedAppointments, " +
                "    (COALESCE(app_stats.appRevenue, 0.00) + COALESCE(inv_stats.invRevenue, 0.00)) AS generatedRevenue " +
                "FROM doctor d " +
                "LEFT JOIN users u ON d.user_id = u.id " +
                "LEFT JOIN (" +
                "    SELECT " +
                "        a.doctor_id, " +
                "        COUNT(a.uuid) AS completedAppointments, " +
                "        COALESCE(SUM(doc.fees), 0.00) AS appRevenue " +
                "    FROM appointment a " +
                "    JOIN doctor doc ON a.doctor_id = doc.uuid " +
                "    WHERE a.is_delete = false AND LOWER(a.status) = 'completed'%s " +
                "    GROUP BY a.doctor_id " +
                ") app_stats ON d.uuid = app_stats.doctor_id " +
                "LEFT JOIN (" +
                "    SELECT " +
                "        p.assigned_doctor, " +
                "        COALESCE(SUM(i.amount_paid), 0.00) AS invRevenue " +
                "    FROM invoices i " +
                "    JOIN patient p ON i.patient_id = p.uuid " +
                "    WHERE i.is_delete = false AND (LOWER(i.status) = 'paid' OR i.amount_paid > 0)%s " +
                "    GROUP BY p.assigned_doctor " +
                ") inv_stats ON d.uuid = inv_stats.assigned_doctor " +
                "WHERE d.is_delete = false " +
                "ORDER BY generatedRevenue DESC",
                appDateFilter, invDateFilter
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
