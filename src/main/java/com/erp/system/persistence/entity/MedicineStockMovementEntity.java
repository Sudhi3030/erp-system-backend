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
@Table("medicine_stock_movement")
public class MedicineStockMovementEntity extends BasicEntity {

    @Id
    private UUID uuid;

    private UUID medicineId;

    private UUID batchId;

    private String movementType; // PURCHASE, PATIENT_ISSUE, DAMAGE, EXPIRY, MANUAL_ADJUSTMENT

    private Integer quantity;

    private Integer balanceAfter;

    private BigDecimal unitPrice;

    private UUID referenceId;

    private String referenceType;

    private String reason;
}

