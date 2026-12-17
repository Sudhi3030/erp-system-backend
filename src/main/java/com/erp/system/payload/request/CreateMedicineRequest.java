package com.erp.system.payload.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class CreateMedicineRequest {

    @NotBlank(message = "medicine.name.is.required")
    private String medicineName;

    private String genericName;

    private String category;

    private String brandName;

    private String manufacturer;

    private String description;

    @NotBlank(message = "medicine.unit.is.required")
    private String unit;

    private BigDecimal price;

    private BigDecimal purchasePrice;

    private BigDecimal sellingPrice;

    private Integer minStock;

    private Integer minimumStockLevel;

    private Integer maxStock;

    private Integer totalQuantity;

    private Integer quantity;

    private Integer stock;

    private Integer totalStock;

    private Integer totalStocks;

    private Integer availableStock;

    private Integer initialStock;

    private UUID userId;
}

