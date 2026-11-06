package com.erp.system.persistence.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(callSuper = true)
@Table("medicine_batch")
public class MedicineBatchEntity extends BasicEntity {

    @Id
    private UUID uuid;

    private UUID medicineId;

    private String batchNumber;

    private LocalDate expiryDate;

    private LocalDate manufacturingDate;

    private BigDecimal purchasePrice;

    private BigDecimal sellingPrice;

    private Integer initialQuantity;

    private Integer availableQuantity;

    private String supplierName;

    private String purchaseReference;
}

