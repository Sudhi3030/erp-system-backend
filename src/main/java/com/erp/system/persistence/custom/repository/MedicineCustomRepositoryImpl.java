package com.erp.system.persistence.custom.repository;

import com.erp.system.payload.response.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Component
@Slf4j
public class MedicineCustomRepositoryImpl implements MedicineCustomRepository {

    private final DatabaseClient databaseClient;

    public MedicineCustomRepositoryImpl(DatabaseClient databaseClient) {
        this.databaseClient = databaseClient;
    }

    @Override
    public Flux<MedicineResponse> getMedicinesWithStock(String search, Boolean active, int limit, long offset) {
        String effStock = "(CASE WHEN COALESCE(b_agg.avail_stock, 0) > 0 THEN b_agg.avail_stock ELSE GREATEST(COALESCE(m.total_stock, 0), COALESCE(m.stock, 0)) END)";
        String minStock = "COALESCE(m.minimum_stock_level, 10)";
        String maxStock = "COALESCE(NULLIF(m.max_stock, 0), " + effStock + ")";
        String effPrice = "COALESCE(NULLIF(m.selling_price, 0), m.purchase_price, 0.00)";
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT ")
           .append("    m.uuid, m.medicine_name AS medicineName, m.generic_name AS genericName, ")
           .append("    m.category, m.brand_name AS brandName, m.manufacturer, m.description, ")
           .append("    m.unit, ")
           .append("    ").append(effPrice).append(" AS price, ")
           .append("    m.purchase_price AS purchasePrice, m.selling_price AS sellingPrice, ")
           .append("    ").append(minStock).append(" AS minStock, ")
           .append("    ").append(minStock).append(" AS minimumStockLevel, ")
           .append("    ").append(maxStock).append(" AS maxStock, ")
           .append("    ").append(effStock).append(" AS totalQuantity, ")
           .append("    ").append(effStock).append(" AS stock, ")
           .append("    ").append(effStock).append(" AS totalStock, ")
           .append("    ").append(effStock).append(" AS totalStocks, ")
           .append("    ").append(effStock).append(" AS availableStock, ")
           .append("    CASE ")
           .append("        WHEN ").append(effStock).append(" <= ").append(minStock).append(" THEN 'OUT_OF_STOCK' ")
           .append("        ELSE 'IN_STOCK' ")
           .append("    END AS stockStatus, ")
           .append("    m.active, m.created_at AS createdAt, m.modified_at AS modifiedAt ")
           .append("FROM medicine m ")
           .append("LEFT JOIN ( ")
           .append("    SELECT medicine_id, SUM(available_quantity) AS avail_stock ")
           .append("    FROM medicine_batch ")
           .append("    WHERE is_delete = false AND active = true AND (expiry_date IS NULL OR expiry_date >= CURRENT_DATE) ")
           .append("    GROUP BY medicine_id ")
           .append(") b_agg ON m.uuid = b_agg.medicine_id ")
           .append("WHERE m.is_delete = false ");

        if (search != null && !search.trim().isEmpty()) {
            String s = search.trim().toLowerCase().replace("'", "''");
            sql.append("AND (LOWER(m.medicine_name) LIKE '%").append(s).append("%' ")
               .append("OR LOWER(m.generic_name) LIKE '%").append(s).append("%' ")
               .append("OR LOWER(m.category) LIKE '%").append(s).append("%' ")
               .append("OR LOWER(m.brand_name) LIKE '%").append(s).append("%' ")
               .append("OR LOWER(m.manufacturer) LIKE '%").append(s).append("%') ");
        }

        if (active != null) {
            sql.append("AND m.active = ").append(active).append(" ");
        }

        sql.append("ORDER BY m.medicine_name ASC ");
        if (limit > 0) {
            sql.append("LIMIT ").append(limit).append(" OFFSET ").append(offset);
        }

        return databaseClient.sql(sql.toString())
                .mapProperties(MedicineResponse.class)
                .all();
    }

    @Override
    public Mono<MedicineResponse> getMedicineByIdWithStock(UUID id) {
        String effStock = "(CASE WHEN COALESCE(b_agg.avail_stock, 0) > 0 THEN b_agg.avail_stock ELSE GREATEST(COALESCE(m.total_stock, 0), COALESCE(m.stock, 0)) END)";
        String minStock = "COALESCE(m.minimum_stock_level, 10)";
        String maxStock = "COALESCE(NULLIF(m.max_stock, 0), " + effStock + ")";
        String effPrice = "COALESCE(NULLIF(m.selling_price, 0), m.purchase_price, 0.00)";
        String sql = "SELECT " +
                "    m.uuid, m.medicine_name AS medicineName, m.generic_name AS genericName, " +
                "    m.category, m.brand_name AS brandName, m.manufacturer, m.description, " +
                "    m.unit, " +
                "    " + effPrice + " AS price, " +
                "    m.purchase_price AS purchasePrice, m.selling_price AS sellingPrice, " +
                "    " + minStock + " AS minStock, " +
                "    " + minStock + " AS minimumStockLevel, " +
                "    " + maxStock + " AS maxStock, " +
                "    " + effStock + " AS totalQuantity, " +
                "    " + effStock + " AS stock, " +
                "    " + effStock + " AS totalStock, " +
                "    " + effStock + " AS totalStocks, " +
                "    " + effStock + " AS availableStock, " +
                "    CASE " +
                "        WHEN " + effStock + " <= " + minStock + " THEN 'OUT_OF_STOCK' " +
                "        ELSE 'IN_STOCK' " +
                "    END AS stockStatus, " +
                "    m.active, m.created_at AS createdAt, m.modified_at AS modifiedAt " +
                "FROM medicine m " +
                "LEFT JOIN ( " +
                "    SELECT medicine_id, SUM(available_quantity) AS avail_stock " +
                "    FROM medicine_batch " +
                "    WHERE is_delete = false AND active = true AND (expiry_date IS NULL OR expiry_date >= CURRENT_DATE) " +
                "    GROUP BY medicine_id " +
                ") b_agg ON m.uuid = b_agg.medicine_id " +
                "WHERE m.uuid = '" + id + "' AND m.is_delete = false";

        return databaseClient.sql(sql)
                .mapProperties(MedicineResponse.class)
                .one();
    }

    @Override
    public Flux<MedicineStockSummaryResponse> getStockSummaries(String search, String status, int limit, long offset) {
        String effStock = "(CASE WHEN COALESCE(b_agg.total_avail, 0) > 0 THEN b_agg.total_avail ELSE GREATEST(COALESCE(m.total_stock, 0), COALESCE(m.stock, 0)) END)";
        String minStock = "COALESCE(m.minimum_stock_level, 10)";
        String maxStock = "COALESCE(NULLIF(m.max_stock, 0), " + effStock + ")";
        String effPrice = "COALESCE(NULLIF(m.selling_price, 0), m.purchase_price, 0.00)";
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT ")
           .append("    m.uuid AS medicineId, ")
           .append("    m.medicine_name AS medicineName, ")
           .append("    m.generic_name AS genericName, ")
           .append("    m.category AS category, ")
           .append("    m.unit AS unit, ")
           .append("    ").append(effPrice).append(" AS price, ")
           .append("    m.purchase_price AS purchasePrice, ")
           .append("    m.selling_price AS sellingPrice, ")
           .append("    ").append(maxStock).append(" AS maxStock, ")
           .append("    ").append(effStock).append(" AS totalQuantity, ")
           .append("    ").append(effStock).append(" AS stock, ")
           .append("    ").append(effStock).append(" AS totalStock, ")
           .append("    ").append(effStock).append(" AS totalStocks, ")
           .append("    ").append(effStock).append(" AS availableStock, ")
           .append("    ").append(minStock).append(" AS minStock, ")
           .append("    ").append(minStock).append(" AS minimumStockLevel, ")
           .append("    COALESCE(b_agg.batch_count, 0) AS activeBatchesCount, ")
           .append("    CASE ")
           .append("        WHEN ").append(effStock).append(" <= ").append(minStock).append(" THEN 'OUT_OF_STOCK' ")
           .append("        ELSE 'IN_STOCK' ")
           .append("    END AS stockStatus ")
           .append("FROM medicine m ")
           .append("LEFT JOIN ( ")
           .append("    SELECT ")
           .append("        medicine_id, ")
           .append("        COUNT(uuid) FILTER (WHERE available_quantity > 0) AS batch_count, ")
           .append("        SUM(available_quantity) AS total_avail ")
           .append("    FROM medicine_batch ")
           .append("    WHERE is_delete = false AND active = true AND (expiry_date IS NULL OR expiry_date >= CURRENT_DATE) ")
           .append("    GROUP BY medicine_id ")
           .append(") b_agg ON m.uuid = b_agg.medicine_id ")
           .append("WHERE m.is_delete = false AND m.active = true ");

        if (search != null && !search.trim().isEmpty()) {
            String s = search.trim().toLowerCase().replace("'", "''");
            sql.append("AND (LOWER(m.medicine_name) LIKE '%").append(s).append("%' ")
               .append("OR LOWER(m.generic_name) LIKE '%").append(s).append("%' ")
               .append("OR LOWER(m.category) LIKE '%").append(s).append("%') ");
        }

        if ("OUT_OF_STOCK".equalsIgnoreCase(status) || "LOW_STOCK".equalsIgnoreCase(status)) {
            sql.append("AND ").append(effStock).append(" <= ").append(minStock).append(" ");
        } else if ("IN_STOCK".equalsIgnoreCase(status)) {
            sql.append("AND ").append(effStock).append(" > ").append(minStock).append(" ");
        }

        sql.append("ORDER BY availableStock ASC, m.medicine_name ASC ")
           .append("LIMIT ").append(limit).append(" OFFSET ").append(offset);

        return databaseClient.sql(sql.toString())
                .mapProperties(MedicineStockSummaryResponse.class)
                .all();
    }

    @Override
    public Mono<Long> countStockSummaries(String search, String status) {
        String effStock = "(CASE WHEN COALESCE(b_agg.total_avail, 0) > 0 THEN b_agg.total_avail ELSE GREATEST(COALESCE(m.total_stock, 0), COALESCE(m.stock, 0)) END)";
        String minStock = "COALESCE(m.minimum_stock_level, 10)";
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT COUNT(*) AS total ")
           .append("FROM medicine m ")
           .append("LEFT JOIN ( ")
           .append("    SELECT medicine_id, SUM(available_quantity) AS total_avail ")
           .append("    FROM medicine_batch ")
           .append("    WHERE is_delete = false AND active = true AND (expiry_date IS NULL OR expiry_date >= CURRENT_DATE) ")
           .append("    GROUP BY medicine_id ")
           .append(") b_agg ON m.uuid = b_agg.medicine_id ")
           .append("WHERE m.is_delete = false AND m.active = true ");

        if (search != null && !search.trim().isEmpty()) {
            String s = search.trim().toLowerCase().replace("'", "''");
            sql.append("AND (LOWER(m.medicine_name) LIKE '%").append(s).append("%' ")
               .append("OR LOWER(m.generic_name) LIKE '%").append(s).append("%' ")
               .append("OR LOWER(m.category) LIKE '%").append(s).append("%') ");
        }

        if ("OUT_OF_STOCK".equalsIgnoreCase(status) || "LOW_STOCK".equalsIgnoreCase(status)) {
            sql.append("AND ").append(effStock).append(" <= ").append(minStock).append(" ");
        } else if ("IN_STOCK".equalsIgnoreCase(status)) {
            sql.append("AND ").append(effStock).append(" > ").append(minStock).append(" ");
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
        String effMedStock = "GREATEST(COALESCE(m.total_stock, 0), COALESCE(m.stock, 0))";
        String sql = "SELECT " +
                "    COUNT(DISTINCT m.uuid) AS totalMedicinesCount, " +
                "    COUNT(b.uuid) AS totalActiveBatchesCount, " +
                "    COALESCE(SUM(CASE WHEN b.uuid IS NOT NULL THEN b.available_quantity ELSE " + effMedStock + " END), 0) AS totalQuantityInStock, " +
                "    COALESCE(SUM(CASE WHEN b.uuid IS NOT NULL THEN b.available_quantity * b.purchase_price ELSE " + effMedStock + " * COALESCE(m.purchase_price, 0.00) END), 0.00) AS totalValuationAtCost, " +
                "    COALESCE(SUM(CASE WHEN b.uuid IS NOT NULL THEN b.available_quantity * b.selling_price ELSE " + effMedStock + " * COALESCE(m.selling_price, 0.00) END), 0.00) AS totalValuationAtSellingPrice " +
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
            String s = search.trim().toLowerCase().replace("'", "''");
            sql.append("AND (LOWER(p.name) LIKE '%").append(s).append("%' ")
               .append("OR LOWER(p.phone_number) LIKE '%").append(s).append("%' ")
               .append("OR LOWER(p.id_number) LIKE '%").append(s).append("%' ")
               .append("OR LOWER(p.patient_id) LIKE '%").append(s).append("%') ");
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
            String s = search.trim().toLowerCase().replace("'", "''");
            sql.append("AND (LOWER(p.name) LIKE '%").append(s).append("%' ")
               .append("OR LOWER(p.phone_number) LIKE '%").append(s).append("%' ")
               .append("OR LOWER(p.id_number) LIKE '%").append(s).append("%') ");
        }

        return databaseClient.sql(sql.toString())
                .map((row, metadata) -> row.get("total", Long.class))
                .one()
                .defaultIfEmpty(0L);
    }

    @Override
    public Flux<MedicineBatchResponse> getBatchesByMedicineWithDetails(UUID medicineId) {
        String sql = "SELECT " +
                "    b.uuid, b.medicine_id AS medicineId, " +
                "    COALESCE(m.medicine_name, 'Unknown') AS medicineName, " +
                "    b.batch_number AS batchNumber, b.expiry_date AS expiryDate, " +
                "    b.manufacturing_date AS manufacturingDate, b.purchase_price AS purchasePrice, " +
                "    b.selling_price AS sellingPrice, b.initial_quantity AS initialQuantity, " +
                "    b.available_quantity AS availableQuantity, b.supplier_name AS supplierName, " +
                "    b.purchase_reference AS purchaseReference, b.active, " +
                "    (b.expiry_date < CURRENT_DATE) AS isExpired, " +
                "    (b.expiry_date - CURRENT_DATE) AS daysUntilExpiry, " +
                "    b.created_at AS createdAt, b.modified_at AS modifiedAt " +
                "FROM medicine_batch b " +
                "LEFT JOIN medicine m ON b.medicine_id = m.uuid " +
                "WHERE b.medicine_id = '" + medicineId + "' AND b.is_delete = false " +
                "ORDER BY b.expiry_date ASC";

        return databaseClient.sql(sql)
                .mapProperties(MedicineBatchResponse.class)
                .all();
    }

    @Override
    public Flux<MedicineStockMovementResponse> getStockMovementsWithDetails(UUID medicineId, String movementType, int limit, long offset) {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT ")
           .append("    sm.uuid, sm.medicine_id AS medicineId, ")
           .append("    COALESCE(m.medicine_name, 'Unknown') AS medicineName, ")
           .append("    sm.batch_id AS batchId, ")
           .append("    COALESCE(b.batch_number, '-') AS batchNumber, ")
           .append("    sm.movement_type AS movementType, sm.quantity, ")
           .append("    sm.balance_after AS balanceAfter, sm.unit_price AS unitPrice, ")
           .append("    sm.reference_id AS referenceId, sm.reference_type AS referenceType, ")
           .append("    sm.reason, sm.created_at AS createdAt ")
           .append("FROM medicine_stock_movement sm ")
           .append("LEFT JOIN medicine m ON sm.medicine_id = m.uuid ")
           .append("LEFT JOIN medicine_batch b ON sm.batch_id = b.uuid ")
           .append("WHERE sm.is_delete = false ");

        if (medicineId != null) {
            sql.append("AND sm.medicine_id = '").append(medicineId).append("' ");
        }

        if (movementType != null && !movementType.trim().isEmpty()) {
            sql.append("AND sm.movement_type = '").append(movementType.trim().replace("'", "''")).append("' ");
        }

        sql.append("ORDER BY sm.created_at DESC ")
           .append("LIMIT ").append(limit).append(" OFFSET ").append(offset);

        return databaseClient.sql(sql.toString())
                .mapProperties(MedicineStockMovementResponse.class)
                .all();
    }

    @Override
    public Flux<MedicinePurchaseResponse> getPurchasesWithItems(String search, LocalDate startDate, LocalDate endDate, int limit, long offset) {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT uuid, supplier_name AS supplierName, invoice_number AS invoiceNumber, ")
           .append("       purchase_date AS purchaseDate, subtotal, tax, discount, total_amount AS totalAmount, ")
           .append("       payment_status AS paymentStatus, notes, created_at AS createdAt ")
           .append("FROM medicine_purchase ")
           .append("WHERE is_delete = false ");

        if (search != null && !search.trim().isEmpty()) {
            String s = search.trim().toLowerCase().replace("'", "''");
            sql.append("AND (LOWER(invoice_number) LIKE '%").append(s).append("%' ")
               .append("OR LOWER(supplier_name) LIKE '%").append(s).append("%') ");
        }

        if (startDate != null) {
            sql.append("AND purchase_date >= '").append(startDate).append("' ");
        }
        if (endDate != null) {
            sql.append("AND purchase_date <= '").append(endDate).append("' ");
        }

        sql.append("ORDER BY purchase_date DESC, created_at DESC ")
           .append("LIMIT ").append(limit).append(" OFFSET ").append(offset);

        return databaseClient.sql(sql.toString())
                .mapProperties(MedicinePurchaseResponse.class)
                .all()
                .collectList()
                .flatMapMany(this::enrichPurchasesWithItemsBatch);
    }

    @Override
    public Mono<MedicinePurchaseResponse> getPurchaseByIdWithItems(UUID id) {
        String sql = "SELECT uuid, supplier_name AS supplierName, invoice_number AS invoiceNumber, " +
                "       purchase_date AS purchaseDate, subtotal, tax, discount, total_amount AS totalAmount, " +
                "       payment_status AS paymentStatus, notes, created_at AS createdAt " +
                "FROM medicine_purchase " +
                "WHERE uuid = '" + id + "' AND is_delete = false";

        return databaseClient.sql(sql)
                .mapProperties(MedicinePurchaseResponse.class)
                .one()
                .flatMap(purchase -> enrichPurchasesWithItemsBatch(List.of(purchase)).next());
    }

    private Flux<MedicinePurchaseResponse> enrichPurchasesWithItemsBatch(List<MedicinePurchaseResponse> purchases) {
        if (purchases.isEmpty()) {
            return Flux.empty();
        }

        String idsList = purchases.stream()
                .map(p -> "'" + p.getUuid() + "'")
                .collect(Collectors.joining(", "));

        String itemsSql = "SELECT " +
                "    pi.uuid, pi.purchase_id AS purchaseId, pi.medicine_id AS medicineId, " +
                "    COALESCE(m.medicine_name, 'Unknown') AS medicineName, " +
                "    pi.batch_number AS batchNumber, pi.expiry_date AS expiryDate, " +
                "    pi.manufacturing_date AS manufacturingDate, pi.quantity, " +
                "    pi.purchase_price AS purchasePrice, pi.selling_price AS sellingPrice, " +
                "    pi.total_amount AS totalAmount " +
                "FROM medicine_purchase_item pi " +
                "LEFT JOIN medicine m ON pi.medicine_id = m.uuid " +
                "WHERE pi.purchase_id IN (" + idsList + ") AND pi.is_delete = false";

        return databaseClient.sql(itemsSql)
                .map((row, metadata) -> {
                    UUID pId = row.get("purchaseId", UUID.class);
                    MedicinePurchaseResponse.PurchaseItemDetail item = MedicinePurchaseResponse.PurchaseItemDetail.builder()
                            .uuid(row.get("uuid", UUID.class))
                            .medicineId(row.get("medicineId", UUID.class))
                            .medicineName(row.get("medicineName", String.class))
                            .batchNumber(row.get("batchNumber", String.class))
                            .expiryDate(row.get("expiryDate", LocalDate.class))
                            .manufacturingDate(row.get("manufacturingDate", LocalDate.class))
                            .quantity(row.get("quantity", Integer.class))
                            .purchasePrice(row.get("purchasePrice", BigDecimal.class))
                            .sellingPrice(row.get("sellingPrice", BigDecimal.class))
                            .totalAmount(row.get("totalAmount", BigDecimal.class))
                            .build();

                    return Map.entry(pId, item);
                })
                .all()
                .collectList()
                .flatMapMany(itemEntries -> {
                    Map<UUID, List<MedicinePurchaseResponse.PurchaseItemDetail>> itemsByPurchase = itemEntries.stream()
                            .collect(Collectors.groupingBy(Map.Entry::getKey,
                                    Collectors.mapping(Map.Entry::getValue, Collectors.toList())));

                    for (MedicinePurchaseResponse purchase : purchases) {
                        purchase.setItems(itemsByPurchase.getOrDefault(purchase.getUuid(), Collections.emptyList()));
                    }

                    return Flux.fromIterable(purchases);
                });
    }

    @Override
    public Flux<MedicineIssueResponse> getIssuesWithItems(UUID patientId, LocalDate startDate, LocalDate endDate, int limit, long offset) {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT ")
           .append("    pmi.uuid, pmi.issue_number AS issueNumber, pmi.patient_id AS patientId, ")
           .append("    COALESCE(p.name, 'Unknown') AS patientName, ")
           .append("    pmi.consultation_id AS consultationId, pmi.invoice_id AS invoiceId, ")
           .append("    COALESCE(inv.invoice_number, '-') AS invoiceNumber, ")
           .append("    pmi.issue_date AS issueDate, pmi.total_amount AS totalAmount, ")
           .append("    pmi.total_cogs AS totalCogs, pmi.status, pmi.notes, pmi.created_at AS createdAt ")
           .append("FROM patient_medicine_issue pmi ")
           .append("LEFT JOIN patient p ON pmi.patient_id = p.uuid ")
           .append("LEFT JOIN invoices inv ON pmi.invoice_id = inv.uuid ")
           .append("WHERE pmi.is_delete = false ");

        if (patientId != null) {
            sql.append("AND pmi.patient_id = '").append(patientId).append("' ");
        }
        if (startDate != null) {
            sql.append("AND pmi.issue_date >= '").append(startDate).append("' ");
        }
        if (endDate != null) {
            sql.append("AND pmi.issue_date <= '").append(endDate).append("' ");
        }

        sql.append("ORDER BY pmi.issue_date DESC, pmi.created_at DESC ");
        if (limit > 0) {
            sql.append("LIMIT ").append(limit).append(" OFFSET ").append(offset);
        }

        return databaseClient.sql(sql.toString())
                .mapProperties(MedicineIssueResponse.class)
                .all()
                .collectList()
                .flatMapMany(this::enrichIssuesWithItemsBatch);
    }

    @Override
    public Mono<MedicineIssueResponse> getIssueByIdWithItems(UUID id) {
        String sql = "SELECT " +
                "    pmi.uuid, pmi.issue_number AS issueNumber, pmi.patient_id AS patientId, " +
                "    COALESCE(p.name, 'Unknown') AS patientName, " +
                "    pmi.consultation_id AS consultationId, pmi.invoice_id AS invoiceId, " +
                "    COALESCE(inv.invoice_number, '-') AS invoiceNumber, " +
                "    pmi.issue_date AS issueDate, pmi.total_amount AS totalAmount, " +
                "    pmi.total_cogs AS totalCogs, pmi.status, pmi.notes, pmi.created_at AS createdAt " +
                "FROM patient_medicine_issue pmi " +
                "LEFT JOIN patient p ON pmi.patient_id = p.uuid " +
                "LEFT JOIN invoices inv ON pmi.invoice_id = inv.uuid " +
                "WHERE pmi.uuid = '" + id + "' AND pmi.is_delete = false";

        return databaseClient.sql(sql)
                .mapProperties(MedicineIssueResponse.class)
                .one()
                .flatMap(issue -> enrichIssuesWithItemsBatch(List.of(issue)).next());
    }

    @Override
    public Flux<MedicineIssueResponse> getIssuesByPatientWithItems(UUID patientId) {
        return getIssuesWithItems(patientId, null, null, 0, 0);
    }

    private Flux<MedicineIssueResponse> enrichIssuesWithItemsBatch(List<MedicineIssueResponse> issues) {
        if (issues.isEmpty()) {
            return Flux.empty();
        }

        String idsList = issues.stream()
                .map(i -> "'" + i.getUuid() + "'")
                .collect(Collectors.joining(", "));

        String itemsSql = "SELECT " +
                "    pii.uuid, pii.issue_id AS issueId, pii.medicine_id AS medicineId, " +
                "    COALESCE(m.medicine_name, 'Unknown') AS medicineName, " +
                "    pii.batch_id AS batchId, COALESCE(b.batch_number, '-') AS batchNumber, " +
                "    pii.quantity, pii.unit_price AS unitPrice, pii.cost_price AS costPrice, " +
                "    pii.total_price AS totalPrice " +
                "FROM patient_medicine_issue_item pii " +
                "LEFT JOIN medicine m ON pii.medicine_id = m.uuid " +
                "LEFT JOIN medicine_batch b ON pii.batch_id = b.uuid " +
                "WHERE pii.issue_id IN (" + idsList + ") AND pii.is_delete = false";

        return databaseClient.sql(itemsSql)
                .map((row, metadata) -> {
                    UUID issId = row.get("issueId", UUID.class);
                    MedicineIssueResponse.IssueItemDetail item = MedicineIssueResponse.IssueItemDetail.builder()
                            .uuid(row.get("uuid", UUID.class))
                            .medicineId(row.get("medicineId", UUID.class))
                            .medicineName(row.get("medicineName", String.class))
                            .batchId(row.get("batchId", UUID.class))
                            .batchNumber(row.get("batchNumber", String.class))
                            .quantity(row.get("quantity", Integer.class))
                            .unitPrice(row.get("unitPrice", BigDecimal.class))
                            .costPrice(row.get("costPrice", BigDecimal.class))
                            .totalPrice(row.get("totalPrice", BigDecimal.class))
                            .build();

                    return Map.entry(issId, item);
                })
                .all()
                .collectList()
                .flatMapMany(itemEntries -> {
                    Map<UUID, List<MedicineIssueResponse.IssueItemDetail>> itemsByIssue = itemEntries.stream()
                            .collect(Collectors.groupingBy(Map.Entry::getKey,
                                    Collectors.mapping(Map.Entry::getValue, Collectors.toList())));

                    for (MedicineIssueResponse issue : issues) {
                        issue.setItems(itemsByIssue.getOrDefault(issue.getUuid(), Collections.emptyList()));
                    }

                    return Flux.fromIterable(issues);
                });
    }
}
