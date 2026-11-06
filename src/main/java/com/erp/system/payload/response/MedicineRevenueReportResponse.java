package com.erp.system.payload.response;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class MedicineRevenueReportResponse {

    private String period; // today, this_week, this_month, this_year, custom, all
    private LocalDate fromDate;
    private LocalDate toDate;
    private BigDecimal medicineSalesRevenue;
    private BigDecimal medicineCogs;
    private BigDecimal medicineGrossProfit;
    private BigDecimal totalPurchases;
    private Long totalIssuesCount;
    private Long totalItemsSold;
}

