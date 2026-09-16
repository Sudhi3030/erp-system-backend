package com.erp.system.persistence.custom.repository;

import com.erp.system.constants.EntityConstants;
import com.erp.system.payload.response.LeadSourceCountDTO;
import com.erp.system.payload.response.RevenueTrendDTO;
import com.erp.system.persistence.custom.builder.*;
import com.erp.system.persistence.custom.constants.JoinType;
import com.erp.system.persistence.entity.AppointmentEntity;
import com.erp.system.persistence.entity.DoctorEntity;
import com.erp.system.persistence.entity.PatientEntity;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Component
@Slf4j
@NoArgsConstructor(force = true)
public class AnalyticsCustomRepository {

    private final DatabaseClient databaseClient;

    public AnalyticsCustomRepository(DatabaseClient databaseClient) {
        this.databaseClient = databaseClient;
    }

    public Flux<RevenueTrendDTO> getRevenueTrend() {
        String sql = "SELECT TO_CHAR(a.appointment_date, 'Mon') AS month, " +
                "COALESCE(SUM(d.fees), 0.00) AS revenue " +
                "FROM appointment a " +
                "JOIN doctor d ON a.doctor_id = d.uuid " +
                "WHERE LOWER(a.status) = 'completed' AND a.is_delete = false " +
                "GROUP BY TO_CHAR(a.appointment_date, 'Mon'), EXTRACT(YEAR FROM a.appointment_date), EXTRACT(MONTH FROM a.appointment_date) " +
                "ORDER BY EXTRACT(YEAR FROM a.appointment_date), EXTRACT(MONTH FROM a.appointment_date)";

        log.info("Revenue trend query: {}", sql);

        return databaseClient.sql(sql)
                .mapProperties(RevenueTrendDTO.class)
                .all();
    }

    public Flux<LeadSourceCountDTO> getLeadSourceBreakdown() {
        CriteriaBuilder cb = new CriteriaBuilder();
        Root<PatientEntity> patientRoot = cb.from(PatientEntity.class);

        List<Predicate> predicates = new ArrayList<>();
        predicates.add(cb.equals(patientRoot.get(EntityConstants.IS_DELETE), false));

        Column sourceCol = Column.builder()
                .columnName("COALESCE(" + patientRoot.get(EntityConstants.LEAD_SOURCE).columnName() + ", 'Other')")
                .alias("source")
                .build();

        Column countCol = Column.builder()
                .columnName("COUNT(" + patientRoot.get(EntityConstants.UUID).columnName() + ")")
                .alias("count")
                .build();

        String query = cb.customQueryBuilder()
                .select(cb.multiSelect(sourceCol, countCol))
                .where(cb.and(predicates.toArray(Predicate[]::new)))
                .getQuery() + " GROUP BY " + sourceCol.columnName() + " ORDER BY count DESC";

        log.info("Lead sources breakdown query: {}", query);

        return databaseClient.sql(query)
                .mapProperties(LeadSourceCountDTO.class)
                .all();
    }

    public Mono<Long> getTotalPatientsCount() {
        CriteriaBuilder cb = new CriteriaBuilder();
        Root<PatientEntity> patientRoot = cb.from(PatientEntity.class);

        List<Predicate> predicates = new ArrayList<>();
        predicates.add(cb.equals(patientRoot.get(EntityConstants.IS_DELETE), false));

        String query = cb.customQueryBuilder()
                .select(cb.count(patientRoot.get(EntityConstants.UUID)))
                .where(cb.and(predicates.toArray(Predicate[]::new)))
                .getQuery();

        return databaseClient.sql(query)
                .map((row, metadata) -> row.get(0, Long.class))
                .one()
                .defaultIfEmpty(0L);
    }

    public Mono<BigDecimal> getTotalPaidRevenue() {
        CriteriaBuilder cb = new CriteriaBuilder();
        Root<AppointmentEntity> appointmentRoot = cb.from(AppointmentEntity.class);
        Root<DoctorEntity> doctorRoot = cb.join(DoctorEntity.class, appointmentRoot.get(EntityConstants.DOCTOR_ID), EntityConstants.UUID, JoinType.JOIN);

        List<Predicate> predicates = new ArrayList<>();
        predicates.add(cb.equals(appointmentRoot.get(EntityConstants.IS_DELETE), false));
        predicates.add(cb.equals(doctorRoot.get(EntityConstants.IS_DELETE), false));
        predicates.add(cb.equals(cb.lower(appointmentRoot.get(EntityConstants.STATUS)), "completed"));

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

    public Mono<BigDecimal> getPendingUnpaidBalance() {
        String sql = "SELECT COALESCE(SUM(d.fees), 0.00) FROM appointment a " +
                "JOIN doctor d ON a.doctor_id = d.uuid " +
                "WHERE LOWER(a.status) NOT IN ('completed', 'cancelled') AND a.is_delete = false AND d.is_delete = false";

        return databaseClient.sql(sql)
                .map((row, metadata) -> row.get(0, BigDecimal.class))
                .one()
                .defaultIfEmpty(BigDecimal.ZERO);
    }
}
