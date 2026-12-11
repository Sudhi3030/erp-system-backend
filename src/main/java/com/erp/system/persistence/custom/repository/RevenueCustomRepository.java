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
        String actDateFilter = "";
        String invDateFilter = "";
        if (range[0] != null && range[1] != null) {
            actDateFilter = String.format(" AND ca.act_date BETWEEN '%s' AND '%s'", range[0], range[1]);
            invDateFilter = String.format(
                    " AND (" +
                    "     i.issue_date BETWEEN '%1$s' AND '%2$s'" +
                    "     OR DATE(i.created_at) BETWEEN '%1$s' AND '%2$s'" +
                    "     OR EXISTS (" +
                    "         SELECT 1 FROM payments pay" +
                    "         WHERE pay.invoice_id = i.uuid" +
                    "           AND pay.is_delete = false" +
                    "           AND DATE(pay.payment_date) BETWEEN '%1$s' AND '%2$s'" +
                    "     )" +
                    " )",
                    range[0], range[1]
            );
        } else if (range[0] != null) {
            actDateFilter = String.format(" AND ca.act_date = '%s'", range[0]);
            invDateFilter = String.format(
                    " AND (" +
                    "     i.issue_date = '%1$s'" +
                    "     OR DATE(i.created_at) = '%1$s'" +
                    "     OR EXISTS (" +
                    "         SELECT 1 FROM payments pay" +
                    "         WHERE pay.invoice_id = i.uuid" +
                    "           AND pay.is_delete = false" +
                    "           AND DATE(pay.payment_date) = '%1$s'" +
                    "     )" +
                    " )",
                    range[0]
            );
        }

        String doctorFilter = "";
        if (doctorId != null) {
            doctorFilter = String.format(" AND (d.uuid = '%s' OR d.user_id = '%s')", doctorId, doctorId);
        }

        String sql = String.format(
                "SELECT " +
                "    d.uuid AS doctorId, " +
                "    COALESCE(NULLIF(d.name, ''), NULLIF(u.name, ''), 'Doctor') AS doctorName, " +
                "    COALESCE(app_stats.completedAppointments, 0) AS completedAppointments, " +
                "    (COALESCE(app_stats.appRevenue, 0.00) + COALESCE(inv_stats.invRevenue, 0.00)) AS totalRevenue " +
                "FROM doctor d " +
                "LEFT JOIN users u ON d.user_id = u.id " +
                "LEFT JOIN (" +
                "    SELECT " +
                "        ca.doctor_id, " +
                "        COUNT(ca.act_id) AS completedAppointments, " +
                "        COALESCE(SUM(ca.fee), 0.00) AS appRevenue " +
                "    FROM (" +
                "        SELECT " +
                "            d_app.uuid AS doctor_id, " +
                "            a.uuid AS act_id, " +
                "            a.appointment_date AS act_date, " +
                "            COALESCE(d_app.fees, 0.00) AS fee " +
                "        FROM appointment a " +
                "        JOIN doctor d_app ON (a.doctor_id = d_app.uuid OR a.doctor_id = d_app.user_id) " +
                "        WHERE a.is_delete = false AND LOWER(a.status) = 'completed' " +
                "        UNION ALL " +
                "        SELECT " +
                "            d_con.uuid AS doctor_id, " +
                "            c.uuid AS act_id, " +
                "            DATE(c.created_at) AS act_date, " +
                "            0.00 AS fee " +
                "        FROM consultation c " +
                "        JOIN doctor d_con ON (c.doctor_id = d_con.uuid OR c.doctor_id = d_con.user_id OR (c.doctor_id IS NULL AND c.user_id = d_con.user_id)) " +
                "        WHERE c.is_delete = false AND LOWER(COALESCE(c.status, '')) != 'cancelled' " +
                "    ) ca " +
                "    WHERE 1=1%s " +
                "    GROUP BY ca.doctor_id " +
                ") app_stats ON d.uuid = app_stats.doctor_id " +
                "LEFT JOIN (" +
                "    SELECT " +
                "        d_inv.uuid AS doctor_id, " +
                "        COALESCE(SUM(i.amount_paid), 0.00) AS invRevenue " +
                "    FROM invoices i " +
                "    JOIN patient p ON i.patient_id = p.uuid " +
                "    JOIN doctor d_inv ON (p.assigned_doctor = d_inv.uuid OR p.assigned_doctor = d_inv.user_id OR (p.assigned_doctor IS NULL AND (i.user_id = d_inv.uuid OR i.user_id = d_inv.user_id))) " +
                "    WHERE i.is_delete = false AND (LOWER(i.status) = 'paid' OR i.amount_paid > 0)%s " +
                "    GROUP BY d_inv.uuid " +
                ") inv_stats ON d.uuid = inv_stats.doctor_id " +
                "WHERE d.is_delete = false%s " +
                "ORDER BY totalRevenue DESC",
                actDateFilter, invDateFilter, doctorFilter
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
        String actDateFilter = "";
        String invDateFilter = "";
        if (range[0] != null && range[1] != null) {
            actDateFilter = String.format(" AND ca.act_date BETWEEN '%s' AND '%s'", range[0], range[1]);
            invDateFilter = String.format(
                    " AND (" +
                    "     i.issue_date BETWEEN '%1$s' AND '%2$s'" +
                    "     OR DATE(i.created_at) BETWEEN '%1$s' AND '%2$s'" +
                    "     OR EXISTS (" +
                    "         SELECT 1 FROM payments pay" +
                    "         WHERE pay.invoice_id = i.uuid" +
                    "           AND pay.is_delete = false" +
                    "           AND DATE(pay.payment_date) BETWEEN '%1$s' AND '%2$s'" +
                    "     )" +
                    " )",
                    range[0], range[1]
            );
        } else if (range[0] != null) {
            actDateFilter = String.format(" AND ca.act_date = '%s'", range[0]);
            invDateFilter = String.format(
                    " AND (" +
                    "     i.issue_date = '%1$s'" +
                    "     OR DATE(i.created_at) = '%1$s'" +
                    "     OR EXISTS (" +
                    "         SELECT 1 FROM payments pay" +
                    "         WHERE pay.invoice_id = i.uuid" +
                    "           AND pay.is_delete = false" +
                    "           AND DATE(pay.payment_date) = '%1$s'" +
                    "     )" +
                    " )",
                    range[0]
            );
        }

        String sql = String.format(
                "SELECT " +
                "    d.uuid AS doctorId, " +
                "    COALESCE(NULLIF(d.name, ''), NULLIF(u.name, ''), 'Doctor') AS doctorName, " +
                "    COALESCE(app_stats.completedAppointments, 0) AS completedAppointments, " +
                "    (COALESCE(app_stats.appRevenue, 0.00) + COALESCE(inv_stats.invRevenue, 0.00)) AS generatedRevenue " +
                "FROM doctor d " +
                "LEFT JOIN users u ON d.user_id = u.id " +
                "LEFT JOIN (" +
                "    SELECT " +
                "        ca.doctor_id, " +
                "        COUNT(ca.act_id) AS completedAppointments, " +
                "        COALESCE(SUM(ca.fee), 0.00) AS appRevenue " +
                "    FROM (" +
                "        SELECT " +
                "            d_app.uuid AS doctor_id, " +
                "            a.uuid AS act_id, " +
                "            a.appointment_date AS act_date, " +
                "            COALESCE(d_app.fees, 0.00) AS fee " +
                "        FROM appointment a " +
                "        JOIN doctor d_app ON (a.doctor_id = d_app.uuid OR a.doctor_id = d_app.user_id) " +
                "        WHERE a.is_delete = false AND LOWER(a.status) = 'completed' " +
                "        UNION ALL " +
                "        SELECT " +
                "            d_con.uuid AS doctor_id, " +
                "            c.uuid AS act_id, " +
                "            DATE(c.created_at) AS act_date, " +
                "            0.00 AS fee " +
                "        FROM consultation c " +
                "        JOIN doctor d_con ON (c.doctor_id = d_con.uuid OR c.doctor_id = d_con.user_id OR (c.doctor_id IS NULL AND c.user_id = d_con.user_id)) " +
                "        WHERE c.is_delete = false AND LOWER(COALESCE(c.status, '')) != 'cancelled' " +
                "    ) ca " +
                "    WHERE 1=1%s " +
                "    GROUP BY ca.doctor_id " +
                ") app_stats ON d.uuid = app_stats.doctor_id " +
                "LEFT JOIN (" +
                "    SELECT " +
                "        d_inv.uuid AS doctor_id, " +
                "        COALESCE(SUM(i.amount_paid), 0.00) AS invRevenue " +
                "    FROM invoices i " +
                "    JOIN patient p ON i.patient_id = p.uuid " +
                "    JOIN doctor d_inv ON (p.assigned_doctor = d_inv.uuid OR p.assigned_doctor = d_inv.user_id OR (p.assigned_doctor IS NULL AND (i.user_id = d_inv.uuid OR i.user_id = d_inv.user_id))) " +
                "    WHERE i.is_delete = false AND (LOWER(i.status) = 'paid' OR i.amount_paid > 0)%s " +
                "    GROUP BY d_inv.uuid " +
                ") inv_stats ON d.uuid = inv_stats.doctor_id " +
                "WHERE d.is_delete = false " +
                "ORDER BY generatedRevenue DESC",
                actDateFilter, invDateFilter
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

    public Mono<java.util.Map<String, BigDecimal>> getOverallRevenueSummary() {
        LocalDate today = LocalDate.now();
        LocalDate weekStart = today.with(DayOfWeek.MONDAY);
        LocalDate weekEnd = today.with(DayOfWeek.SUNDAY);
        LocalDate monthStart = today.withDayOfMonth(1);
        LocalDate monthEnd = today.withDayOfMonth(today.lengthOfMonth());

        String sql = String.format(
                "WITH app_rev AS (" +
                "    SELECT " +
                "        COALESCE(SUM(COALESCE(d.fees, 0.00)), 0.00) AS all_rev, " +
                "        COALESCE(SUM(COALESCE(d.fees, 0.00)) FILTER (WHERE a.appointment_date = '%1$s'), 0.00) AS today_rev, " +
                "        COALESCE(SUM(COALESCE(d.fees, 0.00)) FILTER (WHERE a.appointment_date BETWEEN '%2$s' AND '%3$s'), 0.00) AS week_rev, " +
                "        COALESCE(SUM(COALESCE(d.fees, 0.00)) FILTER (WHERE a.appointment_date BETWEEN '%4$s' AND '%5$s'), 0.00) AS month_rev " +
                "    FROM appointment a " +
                "    JOIN doctor d ON (a.doctor_id = d.uuid OR a.doctor_id = d.user_id) " +
                "    WHERE a.is_delete = false AND d.is_delete = false AND LOWER(a.status) = 'completed'" +
                "), inv_rev AS (" +
                "    SELECT " +
                "        COALESCE(SUM(i.amount_paid), 0.00) AS all_rev, " +
                "        COALESCE(SUM(i.amount_paid) FILTER (WHERE i.issue_date = '%1$s' OR DATE(i.created_at) = '%1$s'), 0.00) AS today_rev, " +
                "        COALESCE(SUM(i.amount_paid) FILTER (WHERE i.issue_date BETWEEN '%2$s' AND '%3$s' OR DATE(i.created_at) BETWEEN '%2$s' AND '%3$s'), 0.00) AS week_rev, " +
                "        COALESCE(SUM(i.amount_paid) FILTER (WHERE i.issue_date BETWEEN '%4$s' AND '%5$s' OR DATE(i.created_at) BETWEEN '%4$s' AND '%5$s'), 0.00) AS month_rev, " +
                "        COALESCE(SUM(GREATEST(COALESCE(i.total_amount, 0.00) - COALESCE(i.amount_paid, 0.00), 0.00)), 0.00) AS pending_amt " +
                "    FROM invoices i " +
                "    WHERE i.is_delete = false" +
                ") " +
                "SELECT " +
                "    (app_rev.all_rev + inv_rev.all_rev) AS all_time, " +
                "    (app_rev.today_rev + inv_rev.today_rev) AS today_rev, " +
                "    (app_rev.week_rev + inv_rev.week_rev) AS week_rev, " +
                "    (app_rev.month_rev + inv_rev.month_rev) AS month_rev, " +
                "    inv_rev.pending_amt AS pending_payments " +
                "FROM app_rev, inv_rev",
                today, weekStart, weekEnd, monthStart, monthEnd
        );

        return databaseClient.sql(sql)
                .map((row, metadata) -> {
                    java.util.Map<String, BigDecimal> map = new java.util.HashMap<>();
                    BigDecimal allTime = row.get("all_time", BigDecimal.class);
                    BigDecimal todayRev = row.get("today_rev", BigDecimal.class);
                    BigDecimal weekRev = row.get("week_rev", BigDecimal.class);
                    BigDecimal monthRev = row.get("month_rev", BigDecimal.class);
                    BigDecimal pendingPayments = row.get("pending_payments", BigDecimal.class);
                    map.put("allTime", allTime != null ? allTime : BigDecimal.ZERO);
                    map.put("today", todayRev != null ? todayRev : BigDecimal.ZERO);
                    map.put("week", weekRev != null ? weekRev : BigDecimal.ZERO);
                    map.put("month", monthRev != null ? monthRev : BigDecimal.ZERO);
                    map.put("pendingPayments", pendingPayments != null ? pendingPayments : BigDecimal.ZERO);
                    return map;
                })
                .one()
                .defaultIfEmpty(java.util.Map.of(
                        "allTime", BigDecimal.ZERO,
                        "today", BigDecimal.ZERO,
                        "week", BigDecimal.ZERO,
                        "month", BigDecimal.ZERO,
                        "pendingPayments", BigDecimal.ZERO
                ));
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
