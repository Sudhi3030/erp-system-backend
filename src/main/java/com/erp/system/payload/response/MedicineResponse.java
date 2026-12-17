package com.erp.system.payload.response;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class MedicineResponse {

    private UUID uuid;
    private String medicineName;
    private String genericName;
    private String category;
    private String brandName;
    private String manufacturer;
    private String description;
    private String unit;
    private BigDecimal price;
    private BigDecimal purchasePrice;
    private BigDecimal sellingPrice;
    private Integer minStock;
    private Integer minimumStockLevel;
    private Integer maxStock;
    private Integer totalQuantity;
    private Integer stock;
    private Integer totalStock;
    private Integer totalStocks;
    private Integer availableStock;
    private String stockStatus;
    private Boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime modifiedAt;
}

