package com.erp.system.payload.response;

import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class TopSellingMedicineResponse {

    private UUID medicineId;
    private String medicineName;
    private String category;
    private String unit;
    private Long totalQuantitySold;
    private BigDecimal totalSalesRevenue;
    private BigDecimal totalCogs;
    private BigDecimal totalGrossProfit;
}

