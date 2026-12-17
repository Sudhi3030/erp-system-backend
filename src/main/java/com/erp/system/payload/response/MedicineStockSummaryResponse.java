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
public class MedicineStockSummaryResponse {

    private UUID medicineId;
    private String medicineName;
    private String genericName;
    private String category;
    private String unit;
    private BigDecimal price;
    private BigDecimal purchasePrice;
    private BigDecimal sellingPrice;
    private Integer maxStock;
    private Integer totalQuantity;
    private Integer stock;
    private Integer totalStock;
    private Integer totalStocks;
    private Integer availableStock;
    private Integer minStock;
    private Integer minimumStockLevel;
    private Integer activeBatchesCount;
    private String stockStatus; // IN_STOCK, LOW_STOCK, OUT_OF_STOCK
}

