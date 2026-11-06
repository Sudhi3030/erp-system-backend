package com.erp.system.persistence.custom.repository;

import com.erp.system.payload.response.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
@Slf4j
public class MedicineCustomRepositoryImpl implements MedicineCustomRepository {

    private final DatabaseClient databaseClient;

    public MedicineCustomRepositoryImpl(DatabaseClient databaseClient) {
        this.databaseClient = databaseClient;
    }

    @Override
    public Flux<MedicineStockSummaryResponse> getStockSummaries(String search, String status, int limit, long offset) {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT ")
           .append("    m.uuid AS medicineId, ")
           .append("    m.medicine_name AS medicineName, ")
           .append("    m.generic_name AS genericName, ")
           .append("    m.category AS category, ")
           .append("    m.unit AS unit, ")
           .append("    m.selling_price AS sellingPrice, ")
           .append("    COALESCE(b_agg.total_avail, 0) AS availableStock, ")
           .append("    m.minimum_stock_level AS minimumStockLevel, ")
           .append("    COALESCE(b_agg.batch_count, 0) AS activeBatchesCount, ")
           .append("    CASE ")
           .append("        WHEN COALESCE(b_agg.total_avail, 0) = 0 THEN 'OUT_OF_STOCK' ")
           .append("        WHEN COALESCE(b_agg.total_avail, 0) <= m.minimum_stock_level THEN 'LOW_STOCK' ")
           .append("        ELSE 'IN_STOCK' ")
           .append("    END AS stockStatus ")
           .append("FROM medicine m ")
           .append("LEFT JOIN ( ")
           .append("    SELECT ")
           .append("        medicine_id, ")
           .append("        COUNT(uuid) AS batch_count, ")
           .append("        SUM(available_quantity) AS total_avail ")
           .append("    FROM medicine_batch ")
           .append("    WHERE is_delete = false AND active = true AND available_quantity > 0 AND expiry_date >= CURRENT_DATE ")
           .append("    GROUP BY medicine_id ")
           .append(") b_agg ON m.uuid = b_agg.medicine_id ")
           .append("WHERE m.is_delete = false AND m.active = true ");

        if (search != null && !search.trim().isEmpty()) {
            sql.append("AND (LOWER(m.medicine_name) LIKE '%").append(search.trim().toLowerCase()).append("%' ")
               .append("OR LOWER(m.generic_name) LIKE '%").append(search.trim().toLowerCase()).append("%' ")
               .append("OR LOWER(m.category) LIKE '%").append(search.trim().toLowerCase()).append("%') ");
        }

        if ("OUT_OF_STOCK".equalsIgnoreCase(status)) {
            sql.append("AND COALESCE(b_agg.total_avail, 0) = 0 ");
        } else if ("LOW_STOCK".equalsIgnoreCase(status)) {
            sql.append("AND COALESCE(b_agg.total_avail, 0) > 0 AND COALESCE(b_agg.total_avail, 0) <= m.minimum_stock_level ");
        } else if ("IN_STOCK".equalsIgnoreCase(status)) {
            sql.append("AND COALESCE(b_agg.total_avail, 0) > m.minimum_stock_level ");
        }

        sql.append("ORDER BY availableStock ASC, m.medicine_name ASC ")
           .append("LIMIT ").append(limit).append(" OFFSET ").append(offset);

        return databaseClient.sql(sql.toString())
                .mapProperties(MedicineStockSummaryResponse.class)
                .all();
    }

    @Override
    public Mono<Long> countStockSummaries(String search, String status) {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT COUNT(*) AS total ")
           .append("FROM medicine m ")
           .append("LEFT JOIN ( ")
           .append("    SELECT medicine_id, SUM(available_quantity) AS total_avail ")
           .append("    FROM medicine_batch ")
           .append("    WHERE is_delete = false AND active = true AND available_quantity > 0 AND expiry_date >= CURRENT_DATE ")
           .append("    GROUP BY medicine_id ")
           .append(") b_agg ON m.uuid = b_agg.medicine_id ")
           .append("WHERE m.is_delete = false AND m.active = true ");

        if (search != null && !search.trim().isEmpty()) {
            sql.append("AND (LOWER(m.medicine_name) LIKE '%").append(search.trim().toLowerCase()).append("%' ")
               .append("OR LOWER(m.generic_name) LIKE '%").append(search.trim().toLowerCase()).append("%' ")
               .append("OR LOWER(m.category) LIKE '%").append(search.trim().toLowerCase()).append("%') ");
        }

        if ("OUT_OF_STOCK".equalsIgnoreCase(status)) {
            sql.append("AND COALESCE(b_agg.total_avail, 0) = 0 ");
        } else if ("LOW_STOCK".equalsIgnoreCase(status)) {
            sql.append("AND COALESCE(b_agg.total_avail, 0) > 0 AND COALESCE(b_agg.total_avail, 0) <= m.minimum_stock_level ");
        } else if ("IN_STOCK".equalsIgnoreCase(status)) {
            sql.append("AND COALESCE(b_agg.total_avail, 0) > m.minimum_stock_level ");
        }

        return databaseClient.sql(sql.toString())
                .map((row, metadata) -> row.get("total", Long.class))
                .one()
                .defaultIfEmpty(0L);
    }

    @Override
    public Flux<MedicineExpiryAlertResponse> getExpiryAlerts(Integer daysThreshold, int limit, long offset) {
        int days = daysThreshold != null ? daysThreshold : 90;
        String sql = "SELECT " +
                "    b.uuid AS batchId, " +
                "    b.medicine_id AS medicineId, " +
                "    m.medicine_name AS medicineName, " +
                "    b.batch_number AS batchNumber, " +
                "    b.expiry_date AS expiryDate, " +
                "    b.available_quantity AS availableQuantity, " +
                "    b.purchase_price AS purchasePrice, " +
                "    (b.expiry_date - CURRENT_DATE) AS daysRemaining, " +
                "    CASE " +
                "        WHEN b.expiry_date < CURRENT_DATE THEN 'EXPIRED' " +
                "        WHEN (b.expiry_date - CURRENT_DATE) <= 30 THEN 'EXPIRING_30_DAYS' " +
                "        WHEN (b.expiry_date - CURRENT_DATE) <= 60 THEN 'EXPIRING_60_DAYS' " +
                "        ELSE 'EXPIRING_90_DAYS' " +
                "    END AS alertCategory " +
                "FROM medicine_batch b " +
                "JOIN medicine m ON b.medicine_id = m.uuid " +
                "WHERE b.is_delete = false AND b.available_quantity > 0 " +
                "  AND b.expiry_date <= (CURRENT_DATE + " + days + ") " +
                "ORDER BY b.expiry_date ASC " +
                "LIMIT " + limit + " OFFSET " + offset;

        return databaseClient.sql(sql)
                .mapProperties(MedicineExpiryAlertResponse.class)
                .all();
    }

    @Override
    public Mono<MedicineStockValuationResponse> getStockValuation() {
        String sql = "SELECT " +
                "    COUNT(DISTINCT m.uuid) AS totalMedicinesCount, " +
                "    COUNT(b.uuid) AS totalActiveBatchesCount, " +
                "    COALESCE(SUM(b.available_quantity), 0) AS totalQuantityInStock, " +
                "    COALESCE(SUM(b.available_quantity * b.purchase_price), 0.00) AS totalValuationAtCost, " +
                "    COALESCE(SUM(b.available_quantity * b.selling_price), 0.00) AS totalValuationAtSellingPrice " +
                "FROM medicine m " +
                "LEFT JOIN medicine_batch b ON m.uuid = b.medicine_id AND b.is_delete = false AND b.active = true AND b.available_quantity > 0 " +
                "WHERE m.is_delete = false AND m.active = true";

        return databaseClient.sql(sql)
                .map((row, metadata) -> {
                    BigDecimal costVal = row.get("totalValuationAtCost", BigDecimal.class);
                    BigDecimal sellVal = row.get("totalValuationAtSellingPrice", BigDecimal.class);
                    BigDecimal cost = costVal != null ? costVal : BigDecimal.ZERO;
                    BigDecimal sell = sellVal != null ? sellVal : BigDecimal.ZERO;

                    return MedicineStockValuationResponse.builder()
                            .totalMedicinesCount(row.get("totalMedicinesCount", Long.class))
                            .totalActiveBatchesCount(row.get("totalActiveBatchesCount", Long.class))
                            .totalQuantityInStock(row.get("totalQuantityInStock", Long.class))
                            .totalValuationAtCost(cost)
                            .totalValuationAtSellingPrice(sell)
                            .potentialProfit(sell.subtract(cost))
                            .build();
                })
                .one()
                .defaultIfEmpty(MedicineStockValuationResponse.builder()
                        .totalMedicinesCount(0L)
                        .totalActiveBatchesCount(0L)
                        .totalQuantityInStock(0L)
                        .totalValuationAtCost(BigDecimal.ZERO)
                        .totalValuationAtSellingPrice(BigDecimal.ZERO)
                        .potentialProfit(BigDecimal.ZERO)
                        .build());
    }

    @Override
    public Mono<MedicineRevenueReportResponse> getRevenueReport(LocalDate fromDate, LocalDate toDate, String period) {
        StringBuilder dateFilterPmi = new StringBuilder();
        StringBuilder dateFilterPur = new StringBuilder();

        if (fromDate != null && toDate != null) {
            dateFilterPmi.append(" AND pmi.issue_date BETWEEN '").append(fromDate).append("' AND '").append(toDate).append("'");
            dateFilterPur.append(" AND purchase_date BETWEEN '").append(fromDate).append("' AND '").append(toDate).append("'");
        } else if (fromDate != null) {
            dateFilterPmi.append(" AND pmi.issue_date >= '").append(fromDate).append("'");
            dateFilterPur.append(" AND purchase_date >= '").append(fromDate).append("'");
        } else if (toDate != null) {
            dateFilterPmi.append(" AND pmi.issue_date <= '").append(toDate).append("'");
            dateFilterPur.append(" AND purchase_date <= '").append(toDate).append("'");
        }

        String salesSql = "SELECT " +
                "    COALESCE(SUM(pmi.total_amount), 0.00) AS salesRevenue, " +
                "    COALESCE(SUM(pmi.total_cogs), 0.00) AS cogs, " +
                "    COUNT(pmi.uuid) AS issuesCount, " +
                "    COALESCE(SUM(item_totals.item_qty), 0) AS itemsSold " +
                "FROM patient_medicine_issue pmi " +
                "LEFT JOIN ( " +
                "    SELECT issue_id, SUM(quantity) AS item_qty " +
                "    FROM patient_medicine_issue_item " +
                "    WHERE is_delete = false " +
                "    GROUP BY issue_id " +
                ") item_totals ON pmi.uuid = item_totals.issue_id " +
                "WHERE pmi.is_delete = false AND pmi.status = 'COMPLETED'" + dateFilterPmi;

        String purchaseSql = "SELECT COALESCE(SUM(total_amount), 0.00) AS totalPurchases " +
                "FROM medicine_purchase " +
                "WHERE is_delete = false" + dateFilterPur;

        return databaseClient.sql(purchaseSql)
                .map((row, metadata) -> {
                    BigDecimal pur = row.get("totalPurchases", BigDecimal.class);
                    return pur != null ? pur : BigDecimal.ZERO;
                })
                .one()
                .defaultIfEmpty(BigDecimal.ZERO)
                .flatMap(totalPurchases -> databaseClient.sql(salesSql)
                        .map((row, metadata) -> {
                            BigDecimal revenue = row.get("salesRevenue", BigDecimal.class);
                            BigDecimal cogs = row.get("cogs", BigDecimal.class);
                            BigDecimal rev = revenue != null ? revenue : BigDecimal.ZERO;
                            BigDecimal cg = cogs != null ? cogs : BigDecimal.ZERO;
                            Long issuesCount = row.get("issuesCount", Long.class);
                            Long itemsSold = row.get("itemsSold", Long.class);

                            return MedicineRevenueReportResponse.builder()
                                    .period(period != null ? period : "custom")
                                    .fromDate(fromDate)
                                    .toDate(toDate)
                                    .medicineSalesRevenue(rev)
                                    .medicineCogs(cg)
                                    .medicineGrossProfit(rev.subtract(cg))
                                    .totalPurchases(totalPurchases)
                                    .totalIssuesCount(issuesCount != null ? issuesCount : 0L)
                                    .totalItemsSold(itemsSold != null ? itemsSold : 0L)
                                    .build();
                        })
                        .one()
                        .defaultIfEmpty(MedicineRevenueReportResponse.builder()
                                .period(period != null ? period : "custom")
                                .fromDate(fromDate)
                                .toDate(toDate)
                                .medicineSalesRevenue(BigDecimal.ZERO)
                                .medicineCogs(BigDecimal.ZERO)
                                .medicineGrossProfit(BigDecimal.ZERO)
                                .totalPurchases(totalPurchases)
                                .totalIssuesCount(0L)
                                .totalItemsSold(0L)
                                .build()));
    }

    @Override
    public Flux<TopSellingMedicineResponse> getTopSellingMedicines(LocalDate fromDate, LocalDate toDate, int limit) {
        StringBuilder dateFilter = new StringBuilder();
        if (fromDate != null && toDate != null) {
            dateFilter.append(" AND pmi.issue_date BETWEEN '").append(fromDate).append("' AND '").append(toDate).append("'");
        } else if (fromDate != null) {
            dateFilter.append(" AND pmi.issue_date >= '").append(fromDate).append("'");
        } else if (toDate != null) {
            dateFilter.append(" AND pmi.issue_date <= '").append(toDate).append("'");
        }

        String sql = "SELECT " +
                "    m.uuid AS medicineId, " +
                "    m.medicine_name AS medicineName, " +
                "    m.category AS category, " +
                "    m.unit AS unit, " +
                "    COALESCE(SUM(i.quantity), 0) AS totalQuantitySold, " +
                "    COALESCE(SUM(i.total_price), 0.00) AS totalSalesRevenue, " +
                "    COALESCE(SUM(i.quantity * i.cost_price), 0.00) AS totalCogs, " +
                "    COALESCE(SUM(i.total_price - (i.quantity * i.cost_price)), 0.00) AS totalGrossProfit " +
                "FROM patient_medicine_issue_item i " +
                "JOIN patient_medicine_issue pmi ON i.issue_id = pmi.uuid " +
                "JOIN medicine m ON i.medicine_id = m.uuid " +
                "WHERE i.is_delete = false AND pmi.is_delete = false AND pmi.status = 'COMPLETED'" + dateFilter + " " +
                "GROUP BY m.uuid, m.medicine_name, m.category, m.unit " +
                "ORDER BY totalQuantitySold DESC, totalSalesRevenue DESC " +
                "LIMIT " + limit;

        return databaseClient.sql(sql)
                .mapProperties(TopSellingMedicineResponse.class)
                .all();
    }

    @Override
    public Flux<PatientMedicineSummaryResponse> getPatientMedicineSummaries(String search, int limit, long offset) {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT ")
           .append("    p.uuid AS patientId, ")
           .append("    p.name AS patientName, ")
           .append("    p.id_number AS idNumber, ")
           .append("    p.phone_number AS phoneNumber, ")
           .append("    COUNT(pmi.uuid) AS totalIssuesCount, ")
           .append("    COALESCE(SUM(pmi.total_amount), 0.00) AS totalBilledAmount, ")
           .append("    COALESCE(SUM(inv.amount_paid), 0.00) AS totalPaidAmount, ")
           .append("    COALESCE(SUM(pmi.total_amount - COALESCE(inv.amount_paid, 0.00)), 0.00) AS totalOutstandingAmount, ")
           .append("    MAX(pmi.issue_date) AS lastIssueDate ")
           .append("FROM patient p ")
           .append("JOIN patient_medicine_issue pmi ON p.uuid = pmi.patient_id AND pmi.is_delete = false ")
           .append("LEFT JOIN invoices inv ON pmi.invoice_id = inv.uuid AND inv.is_delete = false ")
           .append("WHERE p.is_delete = false ");

        if (search != null && !search.trim().isEmpty()) {
            sql.append("AND (LOWER(p.name) LIKE '%").append(search.trim().toLowerCase()).append("%' ")
               .append("OR LOWER(p.phone_number) LIKE '%").append(search.trim().toLowerCase()).append("%' ")
               .append("OR LOWER(p.id_number) LIKE '%").append(search.trim().toLowerCase()).append("%' ")
               .append("OR LOWER(p.patient_id) LIKE '%").append(search.trim().toLowerCase()).append("%') ");
        }

        sql.append("GROUP BY p.uuid, p.name, p.id_number, p.phone_number ")
           .append("ORDER BY lastIssueDate DESC, totalBilledAmount DESC ")
           .append("LIMIT ").append(limit).append(" OFFSET ").append(offset);

        return databaseClient.sql(sql.toString())
                .mapProperties(PatientMedicineSummaryResponse.class)
                .all();
    }

    @Override
    public Mono<Long> countPatientMedicineSummaries(String search) {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT COUNT(DISTINCT p.uuid) AS total ")
           .append("FROM patient p ")
           .append("JOIN patient_medicine_issue pmi ON p.uuid = pmi.patient_id AND pmi.is_delete = false ")
           .append("WHERE p.is_delete = false ");

        if (search != null && !search.trim().isEmpty()) {
            sql.append("AND (LOWER(p.name) LIKE '%").append(search.trim().toLowerCase()).append("%' ")
               .append("OR LOWER(p.phone_number) LIKE '%").append(search.trim().toLowerCase()).append("%' ")
               .append("OR LOWER(p.id_number) LIKE '%").append(search.trim().toLowerCase()).append("%') ");
        }

        return databaseClient.sql(sql.toString())
                .map((row, metadata) -> row.get("total", Long.class))
                .one()
                .defaultIfEmpty(0L);
    }
}

