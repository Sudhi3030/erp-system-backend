package com.erp.system.persistence.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(callSuper = true)
@Table("medicine")
public class MedicineEntity extends BasicEntity {

    @Id
    private UUID uuid;

    private String medicineName;

    private String genericName;

    private String category;

    private String brandName;

    private String manufacturer;

    private String description;

    private String unit;

    private BigDecimal purchasePrice;

    private BigDecimal sellingPrice;

    private Integer minimumStockLevel;

    private Integer maxStock;

    private Integer stock;

    private Integer totalStock;
}

